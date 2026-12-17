package com.campus.health.service;

import com.campus.health.dto.ProfileDTO;
import com.campus.health.entity.UserProfile;
import com.campus.health.mapper.BodyMetricMapper;
import com.campus.health.mapper.UserProfileMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

/**
 * 热量与营养目标计算测试：验证 Mifflin-St Jeor 公式在各活动系数、各目标下的结果
 */
@ExtendWith(MockitoExtension.class)
class ProfileServiceTest {

    @Mock
    private UserProfileMapper profileMapper;

    @Mock
    private BodyMetricMapper bodyMetricMapper;

    @InjectMocks
    private ProfileService profileService;

    private ProfileDTO profileDto(String gender, int age, double height,
                                  double weight, String activity, String goal) {
        ProfileDTO dto = new ProfileDTO();
        dto.setGender(gender);
        dto.setAge(age);
        dto.setHeight(height);
        dto.setWeight(weight);
        dto.setActivityLevel(activity);
        dto.setGoal(goal);
        return dto;
    }

    @Test
    @DisplayName("男性 175cm/70kg/25岁，中等活动，减脂目标")
    void shouldCalculateMaleModerateLose() {
        when(profileMapper.selectOne(any())).thenReturn(null);

        UserProfile saved = profileService.save(
                1L, profileDto("MALE", 25, 175, 70, "MODERATE", "LOSE"));

        assertEquals(2194, saved.getTargetCalorie().intValue(), "目标热量应为 2194 kcal");
        assertEquals(22.9, saved.getBmi(), 0.05, "BMI 应为 22.9");
        assertEquals(137.1, saved.getTargetProtein(), 0.05, "蛋白质目标应为 137.1 g");
        assertEquals(60.9, saved.getTargetFat(), 0.05, "脂肪目标应为 60.9 g");
        
        assertEquals(274.3, saved.getTargetCarb(), 0.05, "碳水目标应为 274.3 g");   
    }

    @Test
    @DisplayName("女性 162cm/55kg/30岁，久坐，保持目标")
    void shouldCalculateFemaleSedentaryKeep() {
        when(profileMapper.selectOne(any())).thenReturn(null);

        UserProfile saved = profileService.save(
                2L, profileDto("FEMALE", 30, 162, 55, "SEDENTARY", "KEEP"));

        assertEquals(1502, saved.getTargetCalorie().intValue(), "目标热量应为 1502 kcal");
        assertEquals(21.0, saved.getBmi(), 0.05, "BMI 应为 21.0");
    }

    @Test
    @DisplayName("男性 180cm/80kg/22岁，高强度，增肌目标")
    void shouldCalculateMaleActiveGain() {
        when(profileMapper.selectOne(any())).thenReturn(null);

        UserProfile saved = profileService.save(
                3L, profileDto("MALE", 22, 180, 80, "ACTIVE", "GAIN"));

        assertEquals(3440, saved.getTargetCalorie().intValue(), "目标热量应为 3440 kcal");
        assertEquals(24.7, saved.getBmi(), 0.05, "BMI 应为 24.7");
    }
}
