package com.matching.cloth.service;

import com.matching.cloth.models.Clothing;
import com.matching.cloth.models.User;
import com.matching.cloth.repositories.ClothRepository;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class ClothService {

    @Autowired
    private ClothRepository clothRepository;

    @Autowired
    private UserService userService;

    @Autowired
    private ClothingService clothingService;

    public List<Clothing> findClothesByUser(User user) {
        return clothRepository.findByUser(user);
    }

    public List<Clothing> findByUsername(String username) {
        Optional<User> userOptional = userService.findByUsername(username);
        if (userOptional.isEmpty()) {
            throw new IllegalArgumentException("User not found with username: " + username);
        }
        return clothRepository.findByUser(userOptional.get());
    }

    public List<Clothing> findByUsernameAndFilters(String username, String mainColor, String subColor,
            Integer clothTypeId) {
        Optional<User> userOptional = userService.findByUsername(username);
        if (userOptional.isEmpty()) {
            throw new IllegalArgumentException("User not found with username: " + username);
        }

        List<Clothing> userClothes = clothRepository.findByUser(userOptional.get());

        return filterClothes(userClothes, mainColor, subColor, clothTypeId);
    }

    public List<Clothing> findByUserIdAndFilters(String username, String mainColor, String subColor, Integer clothTypeId) {
        Optional<User> userOptional = userService.findByUsername(username);
        if (userOptional.isEmpty()) {
            throw new IllegalArgumentException("User not found with ID: " + username);
        }

        List<Clothing> userClothes = clothRepository.findByUser(userOptional.get());

        return filterClothes(userClothes, mainColor, subColor, clothTypeId);
    }

    private List<Clothing> filterClothes(List<Clothing> clothes, String mainColor, String subColor, Integer clothTypeId) {
        return clothes.stream()
                .filter(cloth -> {
                    // Filter by main color if specified
                    if (mainColor != null && !mainColor.trim().isEmpty()) {
                        String clothMainColor = cloth.getDominantColor() != null
                                ? cloth.getDominantColor().getColorCategoryName() : null;
                        if (!mainColor.equalsIgnoreCase(clothMainColor)) {
                            return false;
                        }
                    }

                    if (subColor != null && !subColor.trim().isEmpty()) {
                        String clothSubColor = cloth.getDominantColor() != null
                                ? cloth.getDominantColor().getColorCategoryName() : null;
                        if (!subColor.equalsIgnoreCase(clothSubColor)) {
                            return false;
                        }
                    }

                    if (clothTypeId != null) {
                        Integer clothClothTypeId = cloth.getClothingType().getClothingTypeId();
                        if (!clothTypeId.equals(clothClothTypeId)) {
                            return false;
                        }
                    }

                    return true;
                })
                .collect(Collectors.toList());
    }

    public Clothing saveCloth(String username, int clothTypeId, String filename, String classifiedColorJson) {
        return clothingService.saveCloth(username, clothTypeId, filename, classifiedColorJson);
    }

    public Clothing findClothById(int clothId) {
        Optional<Clothing> clothOptional = clothRepository.findById(clothId);
        return clothOptional.orElse(null);
    }

    public void deleteCloth(int clothId) {
        clothRepository.deleteById(clothId);
    }

    public void deleteClothAndCleanupColors(int clothId) {
        clothingService.deleteClothAndCleanupColors(clothId);
    }
}
