package com.cycads.assist.indexing.util;

import java.io.File;
import java.io.IOException;
import java.io.StringReader;
import java.nio.file.FileSystems;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import java.util.stream.Collectors;

import com.cycads.assist.indexing.entity.Item;
import com.cycads.assist.indexing.entity.IndexResult;
import org.apache.commons.io.IOUtils;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.apache.lucene.analysis.Analyzer;
import org.apache.lucene.analysis.TokenStream;
import org.apache.lucene.document.Document;
import org.apache.lucene.document.Field;
import org.apache.lucene.document.TextField;
import org.apache.lucene.index.*;
import org.apache.lucene.queryparser.classic.ParseException;
import org.apache.lucene.queryparser.classic.QueryParser;
import org.apache.lucene.search.IndexSearcher;
import org.apache.lucene.search.Query;
import org.apache.lucene.search.ScoreDoc;
import org.apache.lucene.search.TopDocs;
import org.apache.lucene.search.highlight.Highlighter;
import org.apache.lucene.search.highlight.InvalidTokenOffsetsException;
import org.apache.lucene.store.Directory;
import org.apache.lucene.store.FSDirectory;

import static com.cycads.assist.indexing.Constants.*;

public final class IndexingUtils {

    private final static Log logger = LogFactory.getLog(IndexingUtils.class);

    /**
     * 私有构造函数
     */
    private IndexingUtils() {
        //ignore
    }

    /**
     * @param analyzer
     */
    public static void saveOrupdateIndexing(String indexingBaseDir,
                                            String indexName,
                                            Analyzer analyzer,
                                            List<? extends Item> domains,
                                            Function<Item, List<Field>> function,
                                            boolean rebuild,
                                            boolean update) {
        Directory indexingDir = null;
        IndexWriter writer = null;

        try {
            //索引存储的文件夹
            File indexingFileDir = new File(indexingBaseDir + File.separator + indexName);
            if (!indexingFileDir.exists()) {
                indexingFileDir.mkdirs();
            }
            //构建索引配置对象
            IndexWriterConfig indexWriterConfig = new IndexWriterConfig(analyzer);

            if (!rebuild) {
                //设置追加模式
                indexWriterConfig.setOpenMode(IndexWriterConfig.OpenMode.CREATE_OR_APPEND);
            }
            //打开索引
            indexingDir = FSDirectory.open(FileSystems.getDefault().getPath(indexingFileDir.getAbsolutePath()));
            writer = new IndexWriter(indexingDir, indexWriterConfig);

            if (rebuild) {
                //删除文件重构索引
                writer.deleteAll();
            }

            for (Item domain : domains) {
                List<Field> fields = function.apply(domain);
                if (fields != null) {
                    Document document = new Document();
                    for (Field field : fields) {
                        document.add(field);
                    }
                    // 更新
                    if (!rebuild && update && document.getField(INDEXING_FIELD_ID) != null) {
                        writer.deleteDocuments(new Term(INDEXING_FIELD_ID,
                                document.getField(INDEXING_FIELD_ID).stringValue()));
                    }
                    writer.addDocument(document);
                }
            }
            writer.flush();
        } catch (Exception e) {
            logger.warn(e.getMessage());
        } finally {
            IOUtils.closeQuietly(writer);
            IOUtils.closeQuietly(indexingDir);
        }
    }


    /**
     * @param analyzer
     */
    public static void buildIndexing(String indexingBaseDir,
                                     String indexName,
                                     Analyzer analyzer,
                                     List<? extends Item> domains,
                                     Function<Item, List<TextField>> function,
                                     boolean rebuild) {
        saveOrupdateIndexing(indexingBaseDir,
                indexName,
                analyzer,
                domains,
                (item) -> function.apply(item).stream().collect(Collectors.toList()),
                rebuild,
                false);
    }

    /**
     * @param term
     * @return
     */
    public static List<IndexResult> searchIndex(String indexingBaseDir,
                                                String indexName,
                                                Analyzer analyzer,
                                                String term) {

        List<IndexResult> searchedResults = new ArrayList<IndexResult>();

        Directory indexingDir = null;
        IndexReader indexReader = null;

        //打开索引
        try {
            indexingDir = FSDirectory.open(FileSystems.getDefault().getPath(indexingBaseDir + File.separator + indexName));
            //
            indexReader = DirectoryReader.open(indexingDir);
            IndexSearcher searcher = new IndexSearcher(indexReader);

            //构建查询分析器
            QueryParser parser = new QueryParser(INDEXING_FIELD_FULL_TEXT, analyzer);
            Query termQuery = parser.parse(fixSearchTerm(term));//TODO term特殊字符处理
            //查询最相似的5条记录
            TopDocs topDocs = searcher.search(termQuery, 10);

            for (ScoreDoc scoreDoc : topDocs.scoreDocs) {
                searchedResults.add(convert2IndexResult(searcher, scoreDoc));
            }

        } catch (IOException | ParseException e) {
            logger.warn(e.getMessage());
        } finally {
            IOUtils.closeQuietly(indexingDir);
            IOUtils.closeQuietly(indexReader);
        }

        return searchedResults;
    }


    /**
     * scoreDoc 对象转 IndexResult对象
     *
     * @param searcher
     * @param scoreDoc
     * @return
     * @throws IOException
     */
    public static IndexResult convert2IndexResult(IndexSearcher searcher,
                                                  ScoreDoc scoreDoc) throws IOException {
        IndexResult indexResult = new IndexResult();
        Document document = searcher.doc(scoreDoc.doc);

        document.getFields().forEach(it -> {
            if (INDEXING_FIELD_ID.equals(it.name())) {
                indexResult.setId(it.stringValue());
            } else if(INDEXING_FIELD_TEXT.equals(it.name())) {
                indexResult.setText(it.stringValue());
            } else if(INDEXING_FIELD_FULL_TEXT.equals(it.name())) {
                indexResult.setFullText(it.stringValue());
            } else if(INDEXING_FIELD_GROUP.equals(it.name())) {
                indexResult.setGroup(it.stringValue());
            } else if(INDEXING_FIELD_UPDATETIME.equals(it.name())) {
//                indexResult.setUpdateTime(it.stringValue());
            } else {
                // 其他字段
                indexResult.getProps().put(it.name(), it.stringValue());
            }
        });

        if (document.getField(INDEXING_FIELD_UPDATETIME) != null) {
        }
        //  把索引名放入结果中，查询多种类别对象时可能会用到
        if (document.getField("indexName") != null)
            indexResult.setIndexName(document.getField("indexName").stringValue());
        indexResult.setScore(scoreDoc.score);
        return indexResult;
    }


    public static String fixSearchTerm(String term) {
        //替换特殊字符
        return term.replaceAll("\\*|\\/|\\|", "");
    }

}
