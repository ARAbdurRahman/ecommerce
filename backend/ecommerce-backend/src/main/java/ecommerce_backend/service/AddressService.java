package ecommerce_backend.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import ecommerce_backend.dto.AddressRequest;
import ecommerce_backend.dto.AddressResponse;
import ecommerce_backend.entity.Address;
import ecommerce_backend.entity.User;
import ecommerce_backend.repository.AddressRepository;

import java.util.List;

@Service
@Transactional
public class AddressService {

    private final AddressRepository repository;

    public AddressService(AddressRepository repository) {
        this.repository = repository;
    }

    public AddressResponse create(
            User user,
            AddressRequest request) {

        Address address = new Address();

        address.setUser(user);
        apply(address, request);

        if (Boolean.TRUE.equals(request.isDefault())) {
            makeOtherAddressesNonDefault(user.getId());
        }

        return toResponse(repository.save(address));
    }

    @Transactional(readOnly = true)
    public List<AddressResponse> getMyAddresses(User user) {

        return repository.findAllByUser_Id(user.getId())
            .stream()
            .map(this::toResponse)
            .toList();
    }

    private void apply(Address address, AddressRequest request) {
        address.setFullName(request.fullName());
        address.setPhone(request.phone());
        address.setAddressLine1(request.addressLine1());
        address.setAddressLine2(request.addressLine2());
        address.setCity(request.city());
        address.setState(request.state());
        address.setPostalCode(request.postalCode());
        address.setCountry(request.country());
        address.setIsDefault(Boolean.TRUE.equals(request.isDefault()));
    }

    private void makeOtherAddressesNonDefault(Long userId) {
        repository.findAllByUser_Id(userId).forEach(address -> {
            address.setIsDefault(false);
            repository.save(address);
        });
    }

    private AddressResponse toResponse(Address address) {
        return new AddressResponse(
            address.getId(),
            address.getFullName(),
            address.getPhone(),
            address.getAddressLine1(),
            address.getAddressLine2(),
            address.getCity(),
            address.getState(),
            address.getPostalCode(),
            address.getCountry(),
            address.getIsDefault()
        );
    }
}
