package com.pb.irc.osbbcore.dto.files;

public enum ResponseStatusEnum {
    SUCCESS,
    ERROR;

    public String getValue() {
        return this.name();
    }
}