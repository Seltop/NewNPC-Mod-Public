package com.nyfaria.newnpcmod.api;

public enum SkinType {
    DEFAULT("default"),
    SLIM("slim"),
    ENTITY("entity")
    ;
    private final String key;

    SkinType(String key) {
        this.key = key;
    }

    public String getKey() {
        return key;
    }
}
