package ru.dndbot.game;

import ru.dndbot.core.EnemyFactory;

import java.util.LinkedHashMap;
import java.util.Map;

public class Campaign {
    private String id;
    private String title;
    private String start;
    private Map<String, Scene> scenes = new LinkedHashMap<>();

    public Campaign() {
    }

    public Campaign(String id, String title, String start, Map<String, Scene> scenes) {
        this.id = id;
        this.title = title;
        this.start = start;
        this.scenes = scenes;
    }

    public Scene scene(String sceneId) {
        Scene s = scenes.get(sceneId);
        if (s == null) {
            throw new IllegalStateException("В кампании «" + id + "» нет сцены «" + sceneId + "»");
        }
        return s;
    }

    public void validate() {
        require(id != null && !id.isBlank(), "у кампании нет id");
        require(scenes.containsKey(start), "стартовая сцена «" + start + "» не найдена");

        for (Map.Entry<String, Scene> e : scenes.entrySet()) {
            String where = "сцена «" + e.getKey() + "»: ";
            Scene scene = e.getValue();
            require(scene.getText() != null && !scene.getText().isBlank(), where + "нет текста");

            for (Choice c : scene.getChoices()) {
                require(c.getText() != null && !c.getText().isBlank(), where + "вариант без текста");
                boolean hasNext = c.getNext() != null;
                boolean hasCheck = c.getCheck() != null;
                boolean hasFight = c.getFight() != null;
                int kinds = (hasNext ? 1 : 0) + (hasCheck ? 1 : 0) + (hasFight ? 1 : 0);
                require(kinds == 1, where + "у варианта «" + c.getText() + "» должно быть ровно одно: next, check или fight");

                if (hasNext) {
                    require(scenes.containsKey(c.getNext()), where + "переход в несуществующую сцену «" + c.getNext() + "»");
                } else if (hasCheck) {
                    SkillCheck ch = c.getCheck();
                    require(ch.getStat() != null, where + "в проверке не указана или неверна характеристика");
                    require(ch.getDifficulty() > 0, where + "сложность проверки должна быть больше 0");
                    require(scenes.containsKey(ch.getSuccess()), where + "нет сцены успеха «" + ch.getSuccess() + "»");
                    require(scenes.containsKey(ch.getFailure()), where + "нет сцены провала «" + ch.getFailure() + "»");
                } else {
                    Encounter f = c.getFight();
                    require(f.getEnemy() != null && EnemyFactory.createEnemy(f.getEnemy()) != null,
                            where + "в бою неизвестный противник «" + f.getEnemy() + "»");
                    require(scenes.containsKey(f.getWin()), where + "нет сцены победы «" + f.getWin() + "»");
                    require(scenes.containsKey(f.getLose()), where + "нет сцены поражения «" + f.getLose() + "»");
                    require(f.getEscape() == null || scenes.containsKey(f.getEscape()),
                            where + "нет сцены побега «" + f.getEscape() + "»");
                }
            }
        }
    }

    private static void require(boolean condition, String message) {
        if (!condition) {
            throw new IllegalStateException("Ошибка в кампании: " + message);
        }
    }

    public String getId() { return id; }
    public String getTitle() { return title; }
    public String getStart() { return start; }
    public Map<String, Scene> getScenes() { return scenes; }
}
