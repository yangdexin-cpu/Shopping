package com.mall.demo.controller;

import com.mall.demo.model.Address;
import com.mall.demo.service.AddressBookService;
import com.mall.demo.service.CartService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/api/addresses")
public class AddressController {

    private final AddressBookService addressService;

    public AddressController(AddressBookService addressService) {
        this.addressService = addressService;
    }

    @GetMapping
    public List<Address> list(
            @RequestHeader(CartService.SESSION_HEADER) String sessionId
    ) {
        requireSession(sessionId);
        return addressService.list(sessionId.trim());
    }

    @GetMapping("/{id}")
    public Address get(
            @RequestHeader(CartService.SESSION_HEADER) String sessionId,
            @PathVariable String id
    ) {
        requireSession(sessionId);
        Address address = addressService.get(sessionId.trim(), id);
        if (address == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "地址不存在");
        }
        return address;
    }

    @GetMapping("/default")
    public Address getDefault(
            @RequestHeader(CartService.SESSION_HEADER) String sessionId
    ) {
        requireSession(sessionId);
        return addressService.getDefault(sessionId.trim());
    }

    @PostMapping
    public Address add(
            @RequestHeader(CartService.SESSION_HEADER) String sessionId,
            @RequestBody Address address
    ) {
        requireSession(sessionId);
        validateAddress(address);
        return addressService.add(sessionId.trim(), address);
    }

    @PutMapping("/{id}")
    public Address update(
            @RequestHeader(CartService.SESSION_HEADER) String sessionId,
            @PathVariable String id,
            @RequestBody Address address
    ) {
        requireSession(sessionId);
        validateAddress(address);
        Address updated = addressService.update(sessionId.trim(), id, address);
        if (updated == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "地址不存在");
        }
        return updated;
    }

    @DeleteMapping("/{id}")
    public void delete(
            @RequestHeader(CartService.SESSION_HEADER) String sessionId,
            @PathVariable String id
    ) {
        requireSession(sessionId);
        addressService.delete(sessionId.trim(), id);
    }

    private static void requireSession(String sessionId) {
        if (sessionId == null || sessionId.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "缺少请求头 " + CartService.SESSION_HEADER);
        }
    }

    private void validateAddress(Address address) {
        if (address.receiverName() == null || address.receiverName().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "请填写收货人");
        }
        if (address.phone() == null || !address.phone().matches("^1\\d{10}$")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "请填写正确的手机号");
        }
        if (address.detail() == null || address.detail().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "请填写详细地址");
        }
    }
}
