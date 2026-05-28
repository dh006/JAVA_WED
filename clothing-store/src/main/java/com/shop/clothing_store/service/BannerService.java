package com.shop.clothing_store.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import com.shop.clothing_store.model.Banner;
import com.shop.clothing_store.repository.BannerRepository;

@Service
public class BannerService {

    @Autowired
    private BannerRepository bannerRepository;

    // Lấy danh sách banner phân trang
    public Page<Banner> findAll(Pageable pageable) {
        return bannerRepository.findAll(pageable);
    }

    // Lấy banner theo id
    public Banner findById(Integer id) {
        return bannerRepository.findById(id).orElse(null);
    }

    // Lưu banner
    public Banner save(Banner banner) {
        return bannerRepository.save(banner);
    }

    // Xóa banner
    public void deleteById(Integer id) {
        bannerRepository.deleteById(id);
    }

    // Ẩn / hiện banner
    public void toggleStatus(Integer id) {

        Banner banner = bannerRepository.findById(id).orElse(null);

        if (banner != null) {

            if (banner.getStatus() == 1) {
                banner.setStatus(0);
            } else {
                banner.setStatus(1);
            }

            bannerRepository.save(banner);
        }
    }
}