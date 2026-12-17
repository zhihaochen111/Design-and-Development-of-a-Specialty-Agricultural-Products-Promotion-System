package com.shanchi.agri.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.shanchi.agri.common.BizException;
import com.shanchi.agri.common.RequireRole;
import com.shanchi.agri.common.Result;
import com.shanchi.agri.common.UserContext;
import com.shanchi.agri.dto.Requests;
import com.shanchi.agri.entity.Address;
import com.shanchi.agri.mapper.AddressMapper;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/addresses")
@RequiredArgsConstructor
@RequireRole("CONSUMER")
public class AddressController {

    private final AddressMapper addressMapper;

    @GetMapping
    public Result<List<Address>> list() {
        return Result.ok(addressMapper.selectList(new QueryWrapper<Address>()
                .eq("user_id", UserContext.userId())
                .orderByDesc("is_default").orderByDesc("id")));
    }

    @PostMapping
    @Transactional
    public Result<Address> create(@Valid @RequestBody Requests.AddressForm req) {
        Long userId = UserContext.userId();
        long count = addressMapper.selectCount(new QueryWrapper<Address>().eq("user_id", userId));
        boolean makeDefault = (req.getIsDefault() != null && req.getIsDefault() == 1) || count == 0;
        if (makeDefault) {
            clearDefault(userId);
        }
        Address address = new Address();
        address.setUserId(userId);
        address.setRecipient(req.getRecipient().trim());
        address.setPhone(req.getPhone().trim());
        address.setRegion(req.getRegion().trim());
        address.setDetail(req.getDetail().trim());
        address.setIsDefault(makeDefault ? 1 : 0);
        address.setCreatedAt(LocalDateTime.now());
        address.setUpdatedAt(LocalDateTime.now());
        addressMapper.insert(address);
        return Result.ok(address);
    }

    @PutMapping("/{id}")
    @Transactional
    public Result<Address> update(@PathVariable Long id, @Valid @RequestBody Requests.AddressForm req) {
        Address address = getOwned(id);
        if (req.getIsDefault() != null && req.getIsDefault() == 1) {
            clearDefault(UserContext.userId());
            address.setIsDefault(1);
        } else if (req.getIsDefault() != null && req.getIsDefault() == 0) {
            address.setIsDefault(0);
        }
        address.setRecipient(req.getRecipient().trim());
        address.setPhone(req.getPhone().trim());
        address.setRegion(req.getRegion().trim());
        address.setDetail(req.getDetail().trim());
        address.setUpdatedAt(LocalDateTime.now());
        addressMapper.updateById(address);
        return Result.ok(addressMapper.selectById(id));
    }

    @PutMapping("/{id}/default")
    @Transactional
    public Result<Void> setDefault(@PathVariable Long id) {
        Address address = getOwned(id);
        clearDefault(UserContext.userId());
        address.setIsDefault(1);
        address.setUpdatedAt(LocalDateTime.now());
        addressMapper.updateById(address);
        return Result.ok();
    }

    @DeleteMapping("/{id}")
    @Transactional
    public Result<Void> delete(@PathVariable Long id) {
        Address address = getOwned(id);
        boolean wasDefault = address.getIsDefault() != null && address.getIsDefault() == 1;
        addressMapper.deleteById(id);
        if (wasDefault) {
            List<Address> rest = addressMapper.selectList(new QueryWrapper<Address>()
                    .eq("user_id", UserContext.userId()).orderByDesc("id"));
            if (!rest.isEmpty()) {
                Address first = rest.get(0);
                first.setIsDefault(1);
                addressMapper.updateById(first);
            }
        }
        return Result.ok();
    }

    private void clearDefault(Long userId) {
        addressMapper.update(null, new UpdateWrapper<Address>()
                .eq("user_id", userId).set("is_default", 0));
    }

    private Address getOwned(Long id) {
        Address address = addressMapper.selectById(id);
        if (address == null || !address.getUserId().equals(UserContext.userId())) {
            throw new BizException(404, "收货地址不存在");
        }
        return address;
    }
}
