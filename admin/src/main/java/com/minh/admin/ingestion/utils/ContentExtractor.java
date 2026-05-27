package com.minh.admin.ingestion.utils;

import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;

public final class ContentExtractor {

    private ContentExtractor() {}

    public static String extractMainContent(String html) {
        Document doc = Jsoup.parse(html);
        removeBoilerplate(doc);

        Element content = doc.selectFirst("article, main");
        if (content == null) {
            content = doc.selectFirst(
                    "div#content, div#main, div#primary, div#page," +
                    "div.post, div.article, div.entry, div.entry-content," +
                    "div.post-content, div#main-content," +
                    "section.content, section#content");
        }
        if (content == null) content = doc.body();

        cleanInnerContent(content);
        return content != null ? content.text().trim() : "";
    }

    private static void removeBoilerplate(Document doc) {
        doc.select("header, nav, footer, aside, noscript, script, style, link, meta, svg").remove();
        doc.select("[class*=ad], [id*=ad], [class*=promo], [id*=promo], [class*=banner], [id*=banner]").remove();
        doc.select("[class*=sidebar], [id*=sidebar]").remove();
    }

    private static void cleanInnerContent(Element el) {
        if (el == null) return;
        el.select("[class*=share], [class*=social], [id*=comments], [class*=comments]").remove();
        el.select("script, style, svg, noscript").remove();
    }
}
