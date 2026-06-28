package com.examagent.knowledgebase.model;

import java.util.ArrayList;
import java.util.List;

public record ParsedDocument(
        List<ParsedSection> sections,
        List<ParsedImage> images,
        List<ParsedTable> tables,
        List<String> warnings
) {

    public ParsedDocument {
        sections = sections == null ? List.of() : List.copyOf(sections);
        images = images == null ? List.of() : List.copyOf(images);
        tables = tables == null ? List.of() : List.copyOf(tables);
        warnings = warnings == null ? List.of() : List.copyOf(warnings);
    }

    public static Builder builder() {
        return new Builder();
    }

    public static final class Builder {
        private final List<ParsedSection> sections = new ArrayList<>();
        private final List<ParsedImage> images = new ArrayList<>();
        private final List<ParsedTable> tables = new ArrayList<>();
        private final List<String> warnings = new ArrayList<>();

        public Builder addSection(ParsedSection section) {
            sections.add(section);
            return this;
        }

        public Builder addImage(ParsedImage image) {
            images.add(image);
            return this;
        }

        public Builder addTable(ParsedTable table) {
            tables.add(table);
            return this;
        }

        public Builder addWarning(String warning) {
            warnings.add(warning);
            return this;
        }

        public ParsedDocument build() {
            return new ParsedDocument(sections, images, tables, warnings);
        }
    }
}
