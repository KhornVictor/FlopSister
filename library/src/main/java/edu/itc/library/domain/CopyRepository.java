package edu.itc.library.domain;

import java.util.Optional;

public interface CopyRepository {

    Optional<Copy> findById(String barcode);

    Copy save(Copy copy);
}