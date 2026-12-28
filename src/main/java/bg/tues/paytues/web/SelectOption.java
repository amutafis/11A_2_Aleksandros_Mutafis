package bg.tues.paytues.web;

import java.util.Arrays;
import java.util.List;
import java.util.function.Function;

/** Ред от падащо меню. */
record SelectOption(String value, String label, boolean selected) {

    static <E extends Enum<E>> List<SelectOption> listOf(E[] values, E selected, Function<E, String> labelOf) {
        return Arrays.stream(values)
                .map(value -> new SelectOption(value.name(), labelOf.apply(value), value == selected))
                .toList();
    }
}
