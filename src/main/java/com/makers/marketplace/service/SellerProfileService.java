package com.makers.marketplace.service;

import com.makers.marketplace.domain.Role;
import com.makers.marketplace.domain.User;
import com.makers.marketplace.dto.PageResponse;
import com.makers.marketplace.dto.SellerProfileDtos.PatchRequest;
import com.makers.marketplace.dto.SellerProfileDtos.ReplaceRequest;
import com.makers.marketplace.dto.SellerProfileDtos.Response;
import com.makers.marketplace.exception.ConflictException;
import com.makers.marketplace.exception.ResourceNotFoundException;
import com.makers.marketplace.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class SellerProfileService {
    private final UserRepository userRepository;

    public SellerProfileService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Transactional(readOnly = true)
    public Response get(Long id) {
        return toResponse(findProfile(id));
    }

    @Transactional(readOnly = true)
    public PageResponse<Response> findAll(String tag, Pageable pageable) {
        Page<User> page = tag == null
                ? userRepository.findByRoleAndStoreDescriptionIsNotNull(Role.SELLER, pageable)
                : userRepository.findDistinctByRoleAndTag(Role.SELLER, tag.trim(), pageable);
        return PageResponse.from(page, SellerProfileService::toResponse);
    }

    @Transactional
    public Response replace(Long id, ReplaceRequest request) {
        User seller = findProfile(id);
        String email = request.email().trim().toLowerCase();
        ensureEmailAvailable(email, seller.getId());
        return toResponse(userRepository.save(apply(seller, request, email)));
    }

    @Transactional
    public Response create(Long id, ReplaceRequest request) {
        User seller = findSeller(id);
        if (seller.getStoreDescription() != null) {
            throw new ConflictException("PROFILE_ALREADY_EXISTS", "Seller profile already exists");
        }
        String email = request.email().trim().toLowerCase();
        ensureEmailAvailable(email, seller.getId());
        return toResponse(userRepository.save(apply(seller, request, email)));
    }

    @Transactional
    public Response patch(Long id, PatchRequest request) {
        User seller = findProfile(id);
        if (request.email() != null) {
            String email = request.email().trim().toLowerCase();
            ensureEmailAvailable(email, seller.getId());
            seller.setEmail(email);
        }
        if (request.storeName() != null) seller.setStoreName(request.storeName().trim());
        if (request.description() != null) seller.setStoreDescription(request.description().trim());
        if (request.tags() != null) seller.setCategoryTags(normalizeTags(request.tags()));
        return toResponse(userRepository.save(seller));
    }

    private void ensureEmailAvailable(String email, Long userId) {
        userRepository.findByEmailIgnoreCase(email)
                .filter(existing -> !existing.getId().equals(userId))
                .ifPresent(existing -> { throw new ConflictException("EMAIL_ALREADY_EXISTS", "Contact email already belongs to another account"); });
    }

    private User findSeller(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Seller profile not found: " + id));
        if (user.getRole() != Role.SELLER) throw new ResourceNotFoundException("Seller profile not found: " + id);
        return user;
    }

    private User findProfile(Long id) {
        User seller = findSeller(id);
        if (seller.getStoreDescription() == null) {
            throw new ResourceNotFoundException("Seller profile not found: " + id);
        }
        return seller;
    }

    private static User apply(User seller, ReplaceRequest request, String email) {
        seller.setStoreName(request.storeName().trim());
        seller.setEmail(email);
        seller.setStoreDescription(request.description().trim());
        seller.setCategoryTags(normalizeTags(request.tags()));
        return seller;
    }

    private static List<String> normalizeTags(List<String> tags) {
        return tags.stream().map(String::trim).distinct().toList();
    }

    private static Response toResponse(User user) {
        return new Response(user.getId(), user.getStoreName(), user.getEmail(),
                user.getStoreDescription(), user.getCategoryTags());
    }
}
