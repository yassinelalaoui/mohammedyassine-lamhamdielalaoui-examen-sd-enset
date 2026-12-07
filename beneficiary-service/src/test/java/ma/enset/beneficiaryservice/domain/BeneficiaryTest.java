package ma.enset.beneficiaryservice.domain;

import ma.enset.beneficiaryservice.exception.InvalidBeneficiaryDataException;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class BeneficiaryTest {

    @Test
    void shouldCreateValidPhysiqueBeneficiary() {
        Beneficiary beneficiary = new Beneficiary(
                "ben-1",
                "Alami",
                "Yassine",
                "011 780 0000123456789012 34",
                BeneficiaryType.PHYSIQUE
        );

        assertThat(beneficiary.getId()).isEqualTo("ben-1");
        assertThat(beneficiary.getNom()).isEqualTo("Alami");
        assertThat(beneficiary.getPrenom()).isEqualTo("Yassine");
        assertThat(beneficiary.getRib()).isEqualTo("011780000012345678901234");
        assertThat(beneficiary.getTypePersonne()).isEqualTo(BeneficiaryType.PHYSIQUE);
    }

    @Test
    void shouldCreateValidMoraleBeneficiaryWithoutPrenom() {
        Beneficiary beneficiary = new Beneficiary(
                "ben-2",
                "ENSET Maroc SARL",
                null,
                "011780000012345678901234",
                BeneficiaryType.MORALE
        );

        assertThat(beneficiary.getNom()).isEqualTo("ENSET Maroc SARL");
        assertThat(beneficiary.getPrenom()).isEmpty();
        assertThat(beneficiary.getTypePersonne()).isEqualTo(BeneficiaryType.MORALE);
    }

    @Test
    void shouldRejectPhysiqueBeneficiaryWithoutPrenom() {
        assertThatThrownBy(() -> new Beneficiary(
                "ben-3",
                "Alami",
                "   ",
                "011780000012345678901234",
                BeneficiaryType.PHYSIQUE
        ))
                .isInstanceOf(InvalidBeneficiaryDataException.class)
                .hasMessageContaining("prénom");
    }

    @Test
    void shouldRejectBeneficiaryWithoutTypePersonne() {
        assertThatThrownBy(() -> new Beneficiary(
                "ben-4",
                "Alami",
                "Yassine",
                "011780000012345678901234",
                null
        ))
                .isInstanceOf(InvalidBeneficiaryDataException.class)
                .hasMessageContaining("type de personne");
    }

    @Test
    void shouldRejectBeneficiaryWithBlankRib() {
        assertThatThrownBy(() -> new Beneficiary(
                "ben-5",
                "Alami",
                "Yassine",
                "   ",
                BeneficiaryType.PHYSIQUE
        ))
                .isInstanceOf(InvalidBeneficiaryDataException.class)
                .hasMessageContaining("RIB");
    }
}
