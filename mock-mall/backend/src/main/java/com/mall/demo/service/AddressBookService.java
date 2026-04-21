package com.mall.demo.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.stereotype.Service;

import com.mall.demo.model.Address;

@Service
public class AddressBookService {

    private final Map<String, List<Address>> addressesBySession = new ConcurrentHashMap<>();

    public List<Address> list(String sessionId) {
        List<Address> addresses = addressesBySession.get(sessionId);
        if (addresses == null) {
            addresses = createDefaultAddresses();
            addressesBySession.put(sessionId, addresses);
        }
        return List.copyOf(addresses);
    }

    public Address get(String sessionId, String id) {
        List<Address> addresses = addressesBySession.get(sessionId);
        if (addresses == null) return null;
        return addresses.stream()
                .filter(a -> a.id().equals(id))
                .findFirst()
                .orElse(null);
    }

    public Address getDefault(String sessionId) {
        List<Address> addresses = list(sessionId);
        return addresses.stream()
                .filter(Address::isDefault)
                .findFirst()
                .orElse(addresses.isEmpty() ? null : addresses.get(0));
    }

    public Address add(String sessionId, Address address) {
        List<Address> addresses = list(sessionId);
        String id = "ADDR-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        boolean isDefault = addresses.isEmpty() || address.isDefault();

        List<Address> updated = new ArrayList<>();
        for (Address a : addresses) {
            if (isDefault) {
                updated.add(new Address(a.id(), a.receiverName(), a.phone(), a.province(),
                        a.city(), a.district(), a.detail(), false));
            } else {
                updated.add(a);
            }
        }

        Address newAddress = new Address(
                id, address.receiverName(), address.phone(),
                address.province(), address.city(), address.district(),
                address.detail(), isDefault
        );
        updated.add(newAddress);
        addressesBySession.put(sessionId, updated);
        return newAddress;
    }

    public Address update(String sessionId, String id, Address address) {
        List<Address> addresses = addressesBySession.get(sessionId);
        if (addresses == null) return null;

        List<Address> updated = new ArrayList<>();
        Address result = null;

        for (Address a : addresses) {
            if (a.id().equals(id)) {
                result = new Address(
                        id, address.receiverName(), address.phone(),
                        address.province(), address.city(), address.district(),
                        address.detail(), address.isDefault()
                );
                updated.add(result);
            } else if (address.isDefault()) {
                updated.add(new Address(a.id(), a.receiverName(), a.phone(), a.province(),
                        a.city(), a.district(), a.detail(), false));
            } else {
                updated.add(a);
            }
        }

        if (result != null) {
            addressesBySession.put(sessionId, updated);
        }
        return result;
    }

    public void delete(String sessionId, String id) {
        List<Address> addresses = addressesBySession.get(sessionId);
        if (addresses == null) return;

        List<Address> updated = new ArrayList<>();
        for (Address a : addresses) {
            if (!a.id().equals(id)) {
                updated.add(a);
            }
        }

        if (updated.size() < addresses.size()) {
            addressesBySession.put(sessionId, updated);
        }
    }

    private List<Address> createDefaultAddresses() {
        List<Address> addresses = new ArrayList<>();
        addresses.add(new Address(
                "ADDR-DEFAULT1",
                "张三",
                "13800138000",
                "上海市",
                "上海市",
                "浦东新区",
                "演示路 88 号星云大厦 10F",
                true
        ));
        addresses.add(new Address(
                "ADDR-DEFAULT2",
                "李四",
                "13900139000",
                "北京市",
                "北京市",
                "朝阳区",
                "国贸中心 A座 2008室",
                false
        ));
        return addresses;
    }
}
