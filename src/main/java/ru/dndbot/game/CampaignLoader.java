package ru.dndbot.game;

import com.google.gson.Gson;
import com.google.gson.JsonParseException;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.io.StringReader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;

public final class CampaignLoader {
    private static final Gson GSON = new Gson();

    private CampaignLoader() {
    }

    public static Campaign fromResource(String path) {
        try (InputStream in = CampaignLoader.class.getResourceAsStream(path)) {
            if (in == null) {
                throw new IllegalArgumentException("Файл кампании не найден: " + path);
            }
            return read(new InputStreamReader(in, StandardCharsets.UTF_8));
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    public static Campaign fromJson(String json) {
        return read(new StringReader(json));
    }

    private static Campaign read(Reader reader) {
        Campaign campaign;
        try {
            campaign = GSON.fromJson(reader, Campaign.class);
        } catch (JsonParseException e) {
            throw new IllegalStateException("Ошибка в кампании: неверный JSON — " + e.getMessage(), e);
        }
        if (campaign == null) {
            throw new IllegalStateException("Ошибка в кампании: пустой файл");
        }
        campaign.validate();
        return campaign;
    }
}
