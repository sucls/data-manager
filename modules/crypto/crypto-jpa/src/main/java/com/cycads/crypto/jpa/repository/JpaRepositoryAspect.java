package com.cycads.crypto.jpa.repository;

import com.cycads.common.base.orm.PagerRecords;
import com.cycads.crypto.jpa.annotation.EncryptDomain;
import com.cycads.crypto.jpa.annotation.EncryptField;
import com.cycads.crypto.jpa.annotation.SignDomain;
import com.cycads.crypto.jpa.annotation.HmacField;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.Signature;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.aspectj.lang.annotation.Pointcut;
import org.aspectj.lang.reflect.MethodSignature;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanWrapper;
import org.springframework.beans.BeanWrapperImpl;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;
import org.springframework.util.DigestUtils;
import org.springframework.util.StringUtils;

import java.lang.annotation.Annotation;
import java.lang.reflect.Array;
import java.lang.reflect.Field;
import java.util.*;
import java.util.function.BiConsumer;
import java.util.function.Predicate;

/**
 * 对IRepository接口方法切面处理
 */
@Aspect
//@Component
public class JpaRepositoryAspect {

    private static final Logger LOGGER = LoggerFactory.getLogger(JpaRepositoryAspect.class);

    private static Map<Class, List<Field>> encryptDomainFields = new HashMap();
    private static Map<Class, List<Field>> signDomainFields = new HashMap();

    // 定义一个切点，匹配所有在JpaRepository接口及其子接口中的方法调用
//    @Pointcut("execution(* com.cycads.common.base.repository.IRepository.*(..)) | (execution(* *(..)) && @within(com.cycads.crypto.jpa.annotation.EncryptRepository))")
//    @Pointcut("execution(* com.cycads.base.agency.repository.AgencyUserRepository.*(..))")
//    @Pointcut("@within(com.cycads.crypto.jpa.annotation.EncryptRepository) | execution(* org.springframework.data.jpa.repository.JpaRepository.*(..))")
    @Pointcut("execution(* org.springframework.data.jpa.repository.JpaRepository.*(..))")
    public void jpaRepositoryMethods() {

    }

    // 在调用JPA仓库方法之前执行
    @Before("jpaRepositoryMethods()")
    public void beforeJpaRepositoryMethod(JoinPoint jp) {
        if (shouldHandleMethod(jp, this::isSave)) {
            Object[] args = jp.getArgs();
            if (args != null && args.length > 0) {
                handleDomainEntity(args[0], (entity, fields) -> {
                    if (entity instanceof EncryptDomain) {
                        handleDomainEncryption((EncryptDomain) entity, fields);
                    } else if (entity instanceof SignDomain) {
                        handleDomainSignature((SignDomain) entity, fields);
                    }
                });
            }
        }
    }

    // 在调用JPA仓库方法之后执行（返回结果）
    @AfterReturning(pointcut = "jpaRepositoryMethods()", returning = "result")
    public Object afterJpaRepositoryMethod(JoinPoint jp, Object result) {
        if (shouldHandleMethod(jp, this::isQuery)) {
            handleDomainEntity(result, (entity, fields) -> {
                if (entity instanceof EncryptDomain) {
                    handleDomainDecryption((EncryptDomain) entity, fields);
                } else if (entity instanceof SignDomain) {

                }
            });
        }
        return result;
    }

    /**
     * 加密
     *
     * @param entity
     * @param fields
     */
    private void handleDomainEncryption(EncryptDomain entity, List<Field> fields) {
        for (Field field : fields) {
            field.setAccessible(true);
            try {
                Object value = field.get(entity);
                if (value != null && value instanceof String strValue) {
                    // fixme 加密
                    String encodeValue = Base64.getEncoder().encodeToString(strValue.getBytes());
                    field.set(entity, encodeValue);
                } else if (value != null && value instanceof String[] arrValue) {
                    String[] newValue = new String[arrValue.length];
                    for (String val : arrValue) {
                        newValue[newValue.length - 1] = Base64.getEncoder().encodeToString(val.getBytes());
                        ;
                    }
                    field.set(entity, newValue);
                }
            } catch (Exception e) {
                LOGGER.error("实体:{} 字段：{} 加密失败", entity.getClass(), field.getName(), e.getMessage());
            }
        }
    }

    /**
     * 解密
     *
     * @param entity
     * @param fields
     */
    private void handleDomainDecryption(EncryptDomain entity, List<Field> fields) {
        for (Field field : fields) {
            field.setAccessible(true);
            try {
                Object value = field.get(entity);
                if (value != null && value instanceof String strValue) {
                    // fixme 解密
                    String rawValue = new String(Base64.getDecoder().decode(strValue));
                    field.set(entity, rawValue);
                } else if (value != null && value instanceof String[] arrValue) {
                    String[] newValue = new String[arrValue.length];
                    for (String val : arrValue) {
                        newValue[newValue.length - 1] = new String(Base64.getDecoder().decode(val));
                    }
                    field.set(entity, newValue);
                }
            } catch (Exception e) {
                LOGGER.error("实体:{} 字段：{} 解密失败", entity.getClass(), field.getName(), e.getMessage());
            }
        }
    }

    /**
     * 签名
     *
     * @param entity
     * @param fields
     */
    private void handleDomainSignature(SignDomain entity, List<Field> fields) {
        List<String> fieldStringValues = new ArrayList();

        // 获取签名字段
        BeanWrapper beanWrapper = new BeanWrapperImpl(entity);
        fields.stream().map(Field::getName).forEach(name -> {
            Object value = beanWrapper.getPropertyValue(name);
            fieldStringValues.add(Objects.toString(value, null));
        });
        // fixme 生成签名
        String sign = DigestUtils.md5DigestAsHex(StringUtils.collectionToDelimitedString(fieldStringValues, "|").getBytes());
        // 设置签名
        entity.setHmac(sign);
    }

    private boolean shouldHandleMethod(JoinPoint jp, Predicate<String> predicate) {
        Signature signature = jp.getSignature();
        if (signature instanceof MethodSignature ms) {
            String name = ms.getMethod().getName();
            return predicate.test(name);
        }
        return false;
    }

    private List<Field> findDomainAnnotationFields(Class<?> clazz, Class<? extends Annotation> annotationClass, Map<Class, List<Field>> cache) {
        List<Field> annotationFields = cache.get(clazz);
        if (annotationFields == null) {
            Field[] fields = clazz.getDeclaredFields();
            List<Field> foundFields = new ArrayList<>();
            for (Field field : fields) {
                var annotation = field.getAnnotation(annotationClass);
                if (annotation != null) {
                    foundFields.add(field);
                }
            }
            cache.put(clazz, foundFields);
        }
        return annotationFields;
    }

    private boolean isSave(String methodName) {
        String name = methodName.toLowerCase();
        return name.contains("save");
    }

    private boolean isQuery(String methodName) {
        String name = methodName.toLowerCase();
        return name.contains("query") || name.contains("find") || name.contains("get");
    }

    private void handleDomainEntity(Object data, BiConsumer<Object, List<Field>> consumer) {
        if (data != null) {
            if (data instanceof Collection list) {
                if (list.size() > 0) {
                    Object entity = list.iterator().next();
                    if (entity instanceof EncryptDomain || entity instanceof SignDomain) {
                        list.forEach(item -> handleDomainEntity(item, consumer));
                    }
                }
            } else if (data instanceof Object[] array) {
                if (array.length > 0) {
                    Object entity = array[0];
                    if (entity instanceof EncryptDomain || entity instanceof SignDomain) {
                        Arrays.stream(array).forEach(item -> handleDomainEntity(item, consumer));
                    }
                }
            } else if (data instanceof PagerRecords pagerRecords) {
                List records = pagerRecords.getRecords();
                handleDomainEntity(records, consumer);
            } else if (data instanceof Page pagerRecords) {
                List records = pagerRecords.getContent();
                handleDomainEntity(records, consumer);
            } else if (data instanceof EncryptDomain) {
                List<Field> encryptFields = findDomainAnnotationFields(data.getClass(), EncryptField.class, encryptDomainFields);
                // 加密
                if (consumer != null && !CollectionUtils.isEmpty(encryptFields)) {
                    consumer.accept(data, encryptFields);
                }
            } else if (data instanceof SignDomain) {
                List<Field> signFields = findDomainAnnotationFields(data.getClass(), HmacField.class, signDomainFields);
                // 签名
                if (consumer != null && CollectionUtils.isEmpty(signFields)) {
                    consumer.accept(data, signFields);
                }
            }
        }
    }
}