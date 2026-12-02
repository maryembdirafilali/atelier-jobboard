package esprit.canditature.dto;

public record AddressDto(
        Long id,
        String street,
        String houseNumber,
        String zipCode,
        Long candidateId
) {
}
