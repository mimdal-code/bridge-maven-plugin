package com.github.mimdal.bridge.bridgefile;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

public final class TagSelector {

    public boolean matches(BridgeFile file, String tagFilter) {
        if (tagFilter == null || tagFilter.isBlank()) {
            return true;
        }

        List<String> requestedTags = Arrays.stream(tagFilter.split(","))
                .map(String::trim)
                .filter(tag -> !tag.isEmpty())
                .toList();

        return file.tags().stream()
                .anyMatch(requestedTags::contains);
    }

    public Optional<List<String>> parse(String tagFilter) {
        if (tagFilter == null || tagFilter.isBlank()) {
            return Optional.empty();
        }

        return Optional.of(
                Arrays.stream(tagFilter.split(","))
                        .map(String::trim)
                        .filter(tag -> !tag.isEmpty())
                        .toList()
        );
    }
}