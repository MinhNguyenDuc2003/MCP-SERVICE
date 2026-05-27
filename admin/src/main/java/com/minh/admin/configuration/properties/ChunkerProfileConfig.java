package com.minh.admin.configuration.properties;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ChunkerProfileConfig {
    private int chunkSize = 800;
    private int minChunkSizeChars = 350;
    private int minChunkLengthToEmbed = 5;
    private int maxNumChunks = 10000;
    private boolean keepSeparator = true;
}
