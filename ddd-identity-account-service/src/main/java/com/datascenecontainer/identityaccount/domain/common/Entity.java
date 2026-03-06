package com.datascenecontainer.identityaccount.domain.common;

public interface Entity<T extends Identifier> {
    T id();
}
