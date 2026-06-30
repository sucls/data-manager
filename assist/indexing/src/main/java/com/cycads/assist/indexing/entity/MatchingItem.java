package com.cycads.assist.indexing.entity;

import jakarta.persistence.MappedSuperclass;
import lombok.Getter;
import lombok.Setter;
import org.springframework.beans.BeanUtils;

import java.util.List;

@Getter
@Setter
@MappedSuperclass
public class MatchingItem extends Item {

    private List<IndexResult> matchingResults;

    private Float score;

    public MatchingItem(Item item) {
        super(item.getId(),item.getText());
        BeanUtils.copyProperties(item,this);
    }

    public List<IndexResult> getMatchingResults() {
        return matchingResults;
    }

    public void setMatchingResults(List<IndexResult> matchingResults) {
        this.matchingResults = matchingResults;
    }
}
