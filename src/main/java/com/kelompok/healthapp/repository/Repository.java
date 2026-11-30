package com.kelompok.healthapp.repository;

import com.kelompok.healthapp.exception.DataNotFoundException;

import java.util.List;
import java.util.Optional;

public interface Repository<T> {
    void save(T item);              // tambah baru, atau timpa kalau id sudah ada

    List<T> findAll();

    Optional<T> findById(String id);

    boolean delete(String id);

    // Versi "wajib ada": kalau tidak ketemu, lempar DataNotFoundException
    default T getById(String id) {
        return findById(id).orElseThrow(
                () -> new DataNotFoundException("Data dengan id " + id + " tidak ditemukan"));
    }
}