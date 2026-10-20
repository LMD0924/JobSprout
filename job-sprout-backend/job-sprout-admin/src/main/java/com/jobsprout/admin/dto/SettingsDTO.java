package com.jobsprout.admin.dto;

import lombok.Data;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;

import java.util.Map;

@Data
public class SettingsDTO {

    @NotEmpty(message = "配置项不能为空")
    @Size(max = 100, message = "一次最多更新 100 个配置项")
    private Map<String, String> settings;
}
