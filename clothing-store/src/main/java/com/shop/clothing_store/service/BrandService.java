package com.shop.clothing_store.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.shop.clothing_store.model.Brand;
import com.shop.clothing_store.repository.BrandRepository;

@Service
public class BrandService {

    @Autowired
    private BrandRepository brandRepository;

    public List<Brand> getAll() {
        return brandRepository.findAll();
    }

    public Brand getById(Integer id) {
        return brandRepository.findById(id).orElse(null);
    }

    public Brand save(Brand brand) {
        return brandRepository.save(brand);
    }

    public void delete(Integer id) {
        brandRepository.deleteById(id);
    }

    public void update(Integer id, Brand brand) {
        Brand old = brandRepository.findById(id).orElse(null);
        if (old != null) {
            old.setName(brand.getName());
            old.setSlug(brand.getSlug());
            old.setImage(brand.getImage());
            old.setDescription(brand.getDescription());
            brandRepository.save(old);
        }
    }
}