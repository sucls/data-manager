package com.cycads.assist.indexing.service.impl;

import org.apache.commons.lang3.StringUtils;
import com.cycads.assist.indexing.entity.Item;
import com.cycads.assist.indexing.util.IndexingUtils;
import com.cycads.assist.indexing.entity.IndexResult;
import com.cycads.assist.indexing.entity.MatchingItem;
import com.cycads.assist.indexing.service.IndexingService;
import org.apache.commons.io.FileUtils;
import org.apache.lucene.analysis.Analyzer;
import org.apache.lucene.analysis.cn.smart.SmartChineseAnalyzer;
import org.apache.lucene.document.TextField;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.function.Function;

@Component
public class IndexingServiceImpl implements IndexingService {

    private String indexingBaseDir;//本地索引存储路径

    private Analyzer analyzer = new SmartChineseAnalyzer();


    @Override
    public List<MatchingItem> matchingItems(List<Item> items, List<? extends Item> records,
                                            Function<Item,List<TextField>> function){

        String indexName = UUID.randomUUID().toString();//索引名称
        //构建索引
        IndexingUtils.buildIndexing(indexingBaseDir,indexName,analyzer,records,function,true);
        //文本检索
        List<MatchingItem> matchingItems = new ArrayList<>();
        for(Item item:items){
            if(StringUtils.isNotEmpty(item.getText())){
                List<IndexResult> results = IndexingUtils.searchIndex(indexingBaseDir,indexName,analyzer,item.getText());

                MatchingItem matchingItem = new MatchingItem(item);
                if(!CollectionUtils.isEmpty(results)){
                    matchingItem.setMappedId(results.get(0).getId());
                    matchingItem.setScore(results.get(0).getScore());
                    matchingItem.setMatchingResults(results);
                }
                matchingItems.add(matchingItem);
            }
        }
        //删除索引文件
        FileUtils.deleteQuietly(new File(indexingBaseDir + File.separator + indexName));
        return matchingItems;
    }

    public IndexingServiceImpl(String indexingBaseDir) {
        this.indexingBaseDir = indexingBaseDir;
    }

    public IndexingServiceImpl() {
        indexingBaseDir();
    }

    private void indexingBaseDir() {
        File indexingDir = new File(FileUtils.getTempDirectory(),".youiIndexing");
        if(!indexingDir.exists()){
            indexingDir.mkdirs();
        }
        this.indexingBaseDir = indexingDir.getAbsolutePath();
    }
}
