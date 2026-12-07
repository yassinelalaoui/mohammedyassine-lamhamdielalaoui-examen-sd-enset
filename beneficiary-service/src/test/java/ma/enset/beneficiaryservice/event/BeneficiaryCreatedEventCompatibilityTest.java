package ma.enset.beneficiaryservice.event;

import com.thoughtworks.xstream.XStream;
import ma.enset.beneficiaryservice.domain.BeneficiaryType;
import org.axonframework.serialization.SimpleSerializedObject;
import org.axonframework.serialization.xml.XStreamSerializer;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class BeneficiaryCreatedEventCompatibilityTest {
    @Test
    void shouldReadOldEventWithoutOwnerField() {
        XStream xStream = new XStream();
        xStream.allowTypes(new Class<?>[]{BeneficiaryCreatedEvent.class, BeneficiaryType.class});
        XStreamSerializer serializer = XStreamSerializer.builder().xStream(xStream).build();
        BeneficiaryCreatedEvent current = new BeneficiaryCreatedEvent(
                "legacy-1", "Legacy", "User", "011780000012345678901234",
                BeneficiaryType.PHYSIQUE, "client-1");
        var serialized = serializer.serialize(current, String.class);
        String oldXml = serialized.getData().replaceAll("<clientId>[^<]*</clientId>", "");
        assertThat(oldXml).doesNotContain("clientId");

        BeneficiaryCreatedEvent restored = serializer.deserialize(new SimpleSerializedObject<>(
                oldXml, String.class, serialized.getType()));
        assertThat(restored.getId()).isEqualTo("legacy-1");
        assertThat(restored.getClientId()).isNull();
    }
}
