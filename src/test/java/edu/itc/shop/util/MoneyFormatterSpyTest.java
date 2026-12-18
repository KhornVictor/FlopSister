package edu.itc.shop.util;

import java.util.Locale;

import static org.assertj.core.api.Assertions.assertThat;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

import edu.itc.shop.domain.Money;

@ExtendWith(MockitoExtension.class)
class MoneyFormatterSpyTest {

    @Spy
    MoneyFormatter formatter = new MoneyFormatter(Locale.GERMANY);

    @Test
    void realFormatterFormatsGermanCurrency() {
        String result = formatter.format(Money.of("49.90"));

        assertThat(result).isEqualTo("49,90 €");
    }

    @Test
    void spyCanOverrideOneMethod() {
        doReturn("n/a").when(formatter).format(Money.ZERO);

        String result = formatter.format(Money.ZERO);

        assertThat(result).isEqualTo("n/a");

        verify(formatter, times(1)).format(Money.ZERO);
    }
}
