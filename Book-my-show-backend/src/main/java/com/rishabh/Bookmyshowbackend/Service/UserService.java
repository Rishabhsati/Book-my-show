package com.rishabh.Bookmyshowbackend.Service;

import com.rishabh.Bookmyshowbackend.DTOs.UserProfileDto;
import com.rishabh.Bookmyshowbackend.Exceptions.DuplicateResourceException;
import com.rishabh.Bookmyshowbackend.Exceptions.ResourceNotFoundException;
import com.rishabh.Bookmyshowbackend.Models.User;
import com.rishabh.Bookmyshowbackend.Repository.UserRepository;
import com.rishabh.Bookmyshowbackend.Requests.UpdateProfileRequest;
import com.rishabh.Bookmyshowbackend.Security.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;

    public UserProfileDto getCurrentUserProfile() {
        Integer userId = SecurityUtils.getCurrentUserId();
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        return UserProfileDto.from(user);
    }

    @Transactional
    public UserProfileDto updateCurrentUserProfile(UpdateProfileRequest request) {
        Integer userId = SecurityUtils.getCurrentUserId();
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        String normalizedMob = request.getMobNo().trim();
        if (!user.getMobNo().equals(normalizedMob) && userRepository.existsByMobNo(normalizedMob)) {
            throw new DuplicateResourceException("Mobile number is already in use");
        }

        user.setName(request.getName().trim());
        user.setMobNo(normalizedMob);
        user = userRepository.save(user);
        return UserProfileDto.from(user);
    }
}
