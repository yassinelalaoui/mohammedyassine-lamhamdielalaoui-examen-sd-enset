package ma.enset.beneficiaryservice.infrastructure;

import ma.enset.beneficiaryservice.exception.InvalidRibException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class SimulatedRibValidationServiceTest {

    private SimulatedRibValidationService ribValidationService;

    @BeforeEach
    void setUp() {
        ribValidationService = new SimulatedRibValidationService();
    }

    @Test
    void shouldAcceptValidMoroccanRib() {
        assertThatCode(() -> ribValidationService.validateRib("011780000012345678901234"))
                .doesNotThrowAnyException();
    }

    @Test
    void shouldAcceptValidMoroccanRibWithSpaces() {
        assertThatCode(() -> ribValidationService.validateRib("011 780 0000123456789012 34"))
                .doesNotThrowAnyException();
    }

    @Test
    void shouldRejectEmptyRib() {
        assertThatThrownBy(() -> ribValidationService.validateRib("   "))
                .isInstanceOf(InvalidRibException.class)
                .hasMessageContaining("vide");

        assertThatThrownBy(() -> ribValidationService.validateRib(null))
                .isInstanceOf(InvalidRibException.class)
                .hasMessageContaining("vide");
    }

    @Test
    void shouldRejectMalformedRib() {
        assertThatThrownBy(() -> ribValidationService.validateRib("01178012345"))
                .isInstanceOf(InvalidRibException.class)
                .hasMessageContaining("24 chiffres");

        assertThatThrownBy(() -> ribValidationService.validateRib("0117800000123456789012AB"))
                .isInstanceOf(InvalidRibException.class)
                .hasMessageContaining("24 chiffres");
    }

    @Test
    void shouldRejectInvalidRibBySimulatedCheck() {
        assertThatThrownBy(() -> ribValidationService.validateRib("000780000012345678901234"))
                .isInstanceOf(InvalidRibException.class)
                .hasMessageContaining("rejeté");

        assertThatThrownBy(() -> ribValidationService.validateRib("011780000012345678901200"))
                .isInstanceOf(InvalidRibException.class)
                .hasMessageContaining("rejeté");

        assertThatThrownBy(() -> ribValidationService.validateRib("111111111111111111111111"))
                .isInstanceOf(InvalidRibException.class)
                .hasMessageContaining("rejeté");
    }
}
