package com.minh.mcpserver.viewmodel;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class GoogleSearchResponseVm {
    private String kind;
    private String title;
    private String htmlTitle;
    private String link;
    private String displayLink;
    private String snippet;
    private String htmlSnippet;
    private String formattedUrl;
    private String htmlFormattedUrl;
    private Object pagemap;
}
