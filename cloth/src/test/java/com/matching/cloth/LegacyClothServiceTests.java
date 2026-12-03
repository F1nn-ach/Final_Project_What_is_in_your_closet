package com.matching.cloth;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.servlet.mvc.support.RedirectAttributesModelMap;

import com.matching.cloth.controllers.AdminDashbordController;
import com.matching.cloth.models.Astrologer;
import com.matching.cloth.models.Clothing;
import com.matching.cloth.models.ClothingColor;
import com.matching.cloth.models.ClothingType;
import com.matching.cloth.models.ColorCategory;
import com.matching.cloth.models.LuckyColor;
import com.matching.cloth.models.LuckyColorType;
import com.matching.cloth.models.User;
import com.matching.cloth.repositories.ClothRepository;
import com.matching.cloth.service.ClothService;
import com.matching.cloth.service.AstrologerService;
import com.matching.cloth.service.ClothingColorService;
import com.matching.cloth.service.ClothingService;
import com.matching.cloth.service.ClothingTypeService;
import com.matching.cloth.service.ColorCategoryService;
import com.matching.cloth.service.LuckyColorService;
import com.matching.cloth.service.LuckyColorTypeService;
import com.matching.cloth.service.UserService;

class LegacyClothServiceTests {

    @Test
    void legacyMatrixUsesPaletteIdsAndLinksColorsToTheirLuckyDay() {
        AstrologerService astrologers = mock(AstrologerService.class);
        LuckyColorService luckyColors = mock(LuckyColorService.class);
        LuckyColorTypeService types = mock(LuckyColorTypeService.class);
        ColorCategoryService colors = mock(ColorCategoryService.class);

        AdminDashbordController controller = new AdminDashbordController();
        ReflectionTestUtils.setField(controller, "astrologerService", astrologers);
        ReflectionTestUtils.setField(controller, "luckyColorService", luckyColors);
        ReflectionTestUtils.setField(controller, "luckyColorTypeService", types);
        ReflectionTestUtils.setField(controller, "colorCategoryService", colors);

        Astrologer astrologer = new Astrologer();
        LuckyColorType type = new LuckyColorType();
        ColorCategory red = new ColorCategory();
        red.setColorCategoryId(7);
        when(astrologers.findAstrologerByName("tester")).thenReturn(astrologer);
        when(types.findByLuckyColorTypeId(1)).thenReturn(Optional.of(type));
        when(colors.findById(7)).thenReturn(Optional.of(red));

        String result = controller.saveMatrixData("tester", 2026, "จันทร์-1:7", null,
                new RedirectAttributesModelMap());

        assertEquals("redirect:/dashboard", result);
        ArgumentCaptor<LuckyColor> captured = ArgumentCaptor.forClass(LuckyColor.class);
        verify(luckyColors).saveOrUpdateLuckyColor(captured.capture());
        LuckyColor saved = captured.getValue();
        assertSame(astrologer, saved.getAstrologer());
        assertSame(type, saved.getLuckyColorType());
        assertEquals("จันทร์", saved.getLuckyDayOfWeek());
        assertEquals(2026, saved.getYear());
        assertSame(saved, saved.getLuckyListColors().get(0).getLuckyColor());
        assertSame(red, saved.getLuckyListColors().get(0).getColorCategory());
    }

    @Test
    void legacyUploadPersistsCurrentColorRelationshipsAndSupportsFiltering() {
        ClothRepository repository = mock(ClothRepository.class);
        UserService users = mock(UserService.class);
        ClothingTypeService types = mock(ClothingTypeService.class);
        ColorCategoryService colors = mock(ColorCategoryService.class);
        ClothingColorService clothingColors = mock(ClothingColorService.class);

        ClothingService current = new ClothingService();
        ReflectionTestUtils.setField(current, "clothRepository", repository);
        ReflectionTestUtils.setField(current, "userService", users);
        ReflectionTestUtils.setField(current, "clothingTypeService", types);
        ReflectionTestUtils.setField(current, "colorCategoryService", colors);
        ReflectionTestUtils.setField(current, "clothingColorService", clothingColors);

        ClothService legacy = new ClothService();
        ReflectionTestUtils.setField(legacy, "clothingService", current);
        ReflectionTestUtils.setField(legacy, "clothRepository", repository);
        ReflectionTestUtils.setField(legacy, "userService", users);

        User user = new User();
        user.setUsername("tester");
        ClothingType type = new ClothingType();
        type.setClothingTypeId(1);
        ColorCategory red = new ColorCategory();
        red.setColorCategoryName("แดง");
        red.setColorCategoryHex("#FF0000");
        when(users.findByUsername("tester")).thenReturn(Optional.of(user));
        when(types.findClothingTypeById(1)).thenReturn(Optional.of(type));
        when(colors.findByColorCategoryName("แดง")).thenReturn(Optional.of(red));
        when(repository.save(any(Clothing.class))).thenAnswer(call -> call.getArgument(0));

        Clothing saved = legacy.saveCloth("tester", 1, "shirt.png",
                "{\"colors\":[{\"color_name\":\"แดง\",\"percentage\":85}]}");

        assertSame(user, saved.getUser());
        assertSame(type, saved.getClothingType());
        assertEquals("shirt.png", saved.getClothingImage());
        assertSame(red, saved.getDominantColor());
        ClothingColor association = saved.getClothingColors().get(0);
        assertSame(saved, association.getClothing());
        assertEquals(85f, association.getPercentage());
        verify(clothingColors).save(association);

        when(repository.findByUser(user)).thenReturn(List.of(saved));
        assertEquals(List.of(saved), legacy.findByUsernameAndFilters("tester", "แดง", null, 1));
        assertEquals(List.of(), legacy.findByUsernameAndFilters("tester", "น้ำเงิน", null, 1));
        assertEquals(List.of(), legacy.findByUsernameAndFilters("tester", null, "น้ำเงิน", 1));
        assertEquals(List.of(), legacy.findByUsernameAndFilters("tester", null, null, 2));
    }
}
