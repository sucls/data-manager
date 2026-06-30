package com.cycads.base.codemap.repository;

import com.cycads.base.codemap.dto.CodemapItemTreeNode;
import com.cycads.base.codemap.entity.CodemapItem;
import com.cycads.common.base.repository.IRepository;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 码表项数据访问
 */
public interface CodemapItemRepository extends IRepository<CodemapItem, Long> {

    /**
     *
     * @param codemapCode
     * @return
     */
    @Query(value = "WITH RECURSIVE t as(\n" +
            "\tselect id,code,text,pid,num,description,inputting,codemap_code, 1 as \"level\", '/'||id as path from youi_codemap_item where codemap_code = ?1 and pid is null \n" +
            "\tunion ALL \n" +
            "\tselect d.id,d.code,d.text,d.pid,d.num,d.description,d.inputting,d.codemap_code, (1+t.\"level\") as \"level\", t.path||'/'||d.id as path from youi_codemap_item d inner join t on d.pid = t.id\n" +
            ")select id,code,text,pid,num,description,inputting,codemap_code as codemapCode,\"level\",path from t",
            nativeQuery = true)
    List<CodemapItemTreeNode> findCodemapItemTree(String codemapCode);

    /**
     *
     * @return
     */
    @Query(value = "select t1.code as codemap_code, t1.caption as codemapCaption, t1.type as codemapType, t2.id, t2.pid, t2.code, t2.text, t2.num, t2.inputting, t2.description from youi_codemap t1\n" +
            "left join youi_codemap_item t2 on t1.code = t2.codemap_code", nativeQuery = true)
    List<CodemapItem> findCodemapItems();

}
