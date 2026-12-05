package net.william278.huskclaims.config;

import de.themoep.minedown.adventure.MineDown;
import de.themoep.minedown.adventure.Util;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.ClickEvent;
import net.kyori.adventure.text.format.TextDecoration;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.*;

class MineDownAdventure5Tests {
    private ClickEvent<?> findClick(Component component) {
        if (component.clickEvent() != null) return component.clickEvent();
        for (Component child : component.children()) {
            ClickEvent<?> click = findClick(child);
            if (click != null) return click;
        }
        return null;
    }

    @ParameterizedTest
    @CsvSource({
        "open_url, https://example.com",
        "open_file, test.txt",
        "run_command, /claim",
        "suggest_command, /trust",
        "change_page, 2",
        "copy_to_clipboard, copied"
    })
    void preservesTypedClickActions(String action, String value) {
        Component component = MineDown.parse("[Action](" + action + "=" + value + ")");
        ClickEvent<?> click = findClick(component);
        assertNotNull(click);
        assertEquals(ClickEvent.Action.NAMES.value(action), click.action());
        if (click.payload() instanceof ClickEvent.Payload.Text text) {
            assertEquals(value, text.value());
        } else {
            assertEquals(Integer.parseInt(value), ((ClickEvent.Payload.Int) click.payload()).integer());
        }
    }

    @Test
    void retainsSlashCommandShorthand() {
        ClickEvent<?> click = findClick(MineDown.parse("[Claim](/claim)"));
        assertNotNull(click);
        assertEquals(ClickEvent.Action.RUN_COMMAND, click.action());
        assertEquals("/claim", ((ClickEvent.Payload.Text) click.payload()).value());
    }

    @Test
    void parsesLegacyResetAndDecorationsWithSealedTextFormats() {
        assertSame(Util.TextControl.RESET, Util.getFormatFromLegacy('r'));
        assertSame(TextDecoration.BOLD, Util.getFormatFromLegacy('l'));
        assertDoesNotThrow(() -> MineDown.parse("&aGreen &lbold&r reset [Help](run_command=/huskclaims help)"));
    }
}
