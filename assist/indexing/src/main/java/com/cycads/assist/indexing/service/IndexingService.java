package com.cycads.assist.indexing.service;

import com.cycads.assist.indexing.entity.Item;
import org.apache.lucene.document.TextField;
import com.cycads.assist.indexing.entity.MatchingItem;

import java.util.List;
import java.util.function.Function;

/** 索引服务 */
public interface IndexingService {


    /**
     * 文本匹配
     * @param items
     * @param records
     * @param function
     * @return
     */
    List<MatchingItem> matchingItems(List<Item> items, List<? extends Item> records,
                                     Function<Item,List<TextField>> function);

}
