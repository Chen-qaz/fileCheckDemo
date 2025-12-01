package com.example.pocdemo.utils;

import com.github.houbb.opencc4j.util.ZhConverterUtil;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 *返回匹配上的关键词信息
 * @author Chen
 */
public class KeywordMatchInfo {
        private boolean matched;
        private List<String> matchedKeywords;
        private String matchedText;
        private int startPosition;
        private int endPosition;
        // 构造方法、getter、setter
        public KeywordMatchInfo(boolean matched, List<String> matchedKeywords) {
            this.matched = matched;
            this.matchedKeywords = matchedKeywords;
        }


        public boolean isMatched() {
            return matched;
        }

        public void setMatched(boolean matched) {
            this.matched = matched;
        }

        public int getEndPosition() {
            return endPosition;
        }

        public void setEndPosition(int endPosition) {
            this.endPosition = endPosition;
        }

        public String getMatchedText() {
            return matchedText;
        }

        public void setMatchedText(String matchedText) {
            this.matchedText = matchedText;
        }

        public int getStartPosition() {
            return startPosition;
        }

        public void setStartPosition(int startPosition) {
            this.startPosition = startPosition;
        }

        public List<String> getMatchedKeywords() {
            return matchedKeywords;
        }

        public void setMatchedKeywords(List<String> matchedKeywords) {
            this.matchedKeywords = matchedKeywords;
        }

        // 简化的静态方法
        public static KeywordMatchInfo noMatch() {
            return new KeywordMatchInfo(false, null);
        }
        public static KeywordMatchInfo detectKeywordsWithDetail(String text, List<List<String>> keywords, int maxGap) {
            if (text == null || text.isEmpty() || keywords == null || keywords.isEmpty()) {
                return KeywordMatchInfo.noMatch();
            }
            List<String> matchWords = new ArrayList<>();
            String textSimplified = ZhConverterUtil.toSimple(text);
            String textTraditional = ZhConverterUtil.toTraditional(text);

            for (List<String> group : keywords) {
                if (group == null || group.isEmpty()) continue;

                StringBuilder regex = new StringBuilder();
                for (int i = 0; i < group.size(); i++) {
                    String kw = Pattern.quote(group.get(i).trim());
                    if (kw.isEmpty()) continue;

                    regex.append(kw);
                    if (i < group.size() - 1) {
                        regex.append(".{0,").append(maxGap).append("}");
                    }
                }

                Pattern pattern = Pattern.compile(regex.toString(), Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE);

                // 尝试在简体文本中匹配
                Matcher matcherSimplified = pattern.matcher(textSimplified);
                if (matcherSimplified.find()) {
                    return new KeywordMatchInfo(true, group);
                }

                // 尝试在繁体文本中匹配
                Matcher matcherTraditional = pattern.matcher(textTraditional);
                if (matcherTraditional.find()) {
                    return new KeywordMatchInfo(true, group);
                }
            }
            return KeywordMatchInfo.noMatch();
        }
    }



