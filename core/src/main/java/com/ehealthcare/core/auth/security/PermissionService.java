package com.ehealthcare.core.auth.security;

import com.ehealthcare.core.auth.entity.PhanQuyen;
import com.ehealthcare.core.auth.entity.PhanQuyenId;
import com.ehealthcare.core.auth.repository.PhanQuyenRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

@Component("perm")
@RequiredArgsConstructor
public class PermissionService {
    private final PhanQuyenRepository phanQuyenRepository;

    public boolean canView(String maChucNang) {
        CurrentUser user = getCurrentUser();
        if (user == null) return false;
        return phanQuyenRepository.findById(new PhanQuyenId(user.maVaiTro(), maChucNang))
                .map(PhanQuyen::getQuyenXem)
                .orElse(false);
    }

    public boolean canEdit(String maChucNang) {
        CurrentUser user = getCurrentUser();
        if (user == null) return false;
        return phanQuyenRepository.findById(new PhanQuyenId(user.maVaiTro(), maChucNang))
                .map(PhanQuyen::getQuyenSua)
                .orElse(false);
    }

    private CurrentUser getCurrentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.getPrincipal() instanceof CurrentUser user) {
            return user;
        }
        return null;
    }
}