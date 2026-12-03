package com.gallery.batch;

import lombok.Getter;
import lombok.Setter;
import org.springframework.batch.infrastructure.item.ItemCountAware;

@Getter
@Setter
public class AlbumRow implements ItemCountAware {
    private String name;
    private String description;
    private String owner;
    private int lineNumber;

    @Override
    public void setItemCount(int count) {
        this.lineNumber = count + 1;
    }
}
