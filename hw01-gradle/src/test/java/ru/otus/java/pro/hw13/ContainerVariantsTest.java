package ru.otus.java.pro.hw13;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ru.otus.java.pro.hw13.appcontainer.AppComponentsContainerImpl;
import ru.otus.java.pro.hw13.appcontainer.api.AppComponent;
import ru.otus.java.pro.hw13.appcontainer.api.AppComponentsContainerConfig;
import ru.otus.java.pro.hw13.multiconfig.AppConfig1;
import ru.otus.java.pro.hw13.multiconfig.AppConfig2;
import ru.otus.java.pro.hw13.services.GameProcessor;
import ru.otus.java.pro.hw13.services.PlayerService;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ContainerVariantsTest {

    @Test
    @DisplayName("Несколько конфигураций обрабатываются по order, а не по порядку аргументов")
    void shouldWireComponentsFromSeveralConfigs() {
        var container = new AppComponentsContainerImpl(AppConfig2.class, AppConfig1.class);

        GameProcessor gameProcessor = container.getAppComponent(GameProcessor.class);
        PlayerService playerService = container.getAppComponent("playerService");

        assertThat(gameProcessor).isNotNull();
        assertThat(playerService).isNotNull();
        assertThat(container.getAppComponent(GameProcessor.class)).isSameAs(gameProcessor);
    }

    @Test
    @DisplayName("Конструктор по имени пакета находит все конфигурации пакета")
    void shouldLoadConfigsFromPackage() {
        var fromSingleConfig = new AppComponentsContainerImpl("ru.otus.java.pro.hw13.config");
        var fromSplitConfigs = new AppComponentsContainerImpl("ru.otus.java.pro.hw13.multiconfig");

        assertThat(fromSingleConfig.getAppComponent(GameProcessor.class)).isNotNull();
        assertThat((Object) fromSplitConfigs.getAppComponent("gameProcessor")).isInstanceOf(GameProcessor.class);
    }

    @Test
    @DisplayName("Класс без аннотации конфигурации отклоняется")
    void shouldRejectClassThatIsNotConfig() {
        assertThatThrownBy(() -> new AppComponentsContainerImpl(String.class))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("is not config");
    }

    @Test
    @DisplayName("Поиск по типу падает, если подходящих компонентов не один")
    void shouldRejectAmbiguousAndMissingComponents() {
        var container = new AppComponentsContainerImpl(AmbiguousConfig.class);

        assertThat((Object) container.getAppComponent("first")).isEqualTo("first");
        assertThatThrownBy(() -> container.getAppComponent(String.class))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> container.getAppComponent("missing"))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @AppComponentsContainerConfig(order = 0)
    public static class AmbiguousConfig {

        @AppComponent(order = 0, name = "first")
        public String first() {
            return "first";
        }

        @AppComponent(order = 1, name = "second")
        public String second() {
            return "second";
        }
    }
}
