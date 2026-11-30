package com.kelompok.healthapp.repository;

import java.util.List;
import java.util.Optional;

public interface Repository<T> {
    void save(T item);              // tambah baru, atau timpa kalau id sudah ada

    List<T> findAll();

    Optional<T> findById(String id);

    boolean delete(String id);
}