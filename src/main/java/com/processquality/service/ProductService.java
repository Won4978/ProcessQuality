package com.processquality.service;

import com.processquality.dto.ProductDTO;
import com.processquality.mapper.ProductMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ProductService {
    private final ProductMapper productMapper;

    public List<ProductDTO> findAll() { return productMapper.findAll(); }
    public ProductDTO findById(Long id) { return productMapper.findById(id); }
    public List<ProductDTO> searchByEdp(String edp) {
        if (edp == null || edp.isBlank()) return productMapper.findAll();
        return productMapper.searchByEdp(edp.trim());
    }

    // EDP는 M4001~M4999, M5001~M5999, M6001~M6999만 허용한다.
    public static String validateEdp(String edp, String size) {
        if (!List.of("M4", "M5", "M6").contains(size)) {
            throw new IllegalArgumentException("サイズが正しくありません。");
        }
        if (edp == null || !edp.trim().matches(size + "[0-9]{3}") || edp.trim().endsWith("000")) {
            throw new IllegalArgumentException("EDPはサイズに対応する形式で入力してください。（例：M4001）");
        }
        return edp.trim();
    }

    public void register(String edp, String size) {
        ProductDTO product = new ProductDTO();
        product.setEdp(validateEdp(edp, size));
        product.setSize(size);
        productMapper.insert(product);
    }

    // 작업 이력이 있는 제품은 EDP만 정정할 수 있다. 사이즈 변경은 통계를 왜곡할 수 있다.
    @Transactional
    public void update(Long id, String edp, String size) {
        String validEdp = validateEdp(edp, size);
        ProductDTO product = productMapper.lockById(id);
        if (product == null) throw new IllegalArgumentException("製品が存在しません。");
        if (productMapper.countWorks(id) > 0 && !product.getSize().equals(size)) {
            throw new IllegalArgumentException("作業履歴がある製品のサイズは変更できません。");
        }
        product.setEdp(validEdp);
        product.setSize(size);
        productMapper.update(product);
    }

    // 작업번호가 연결된 제품은 삭제할 수 없다.
    @Transactional
    public void delete(Long id) {
        if (productMapper.lockById(id) == null) throw new IllegalArgumentException("製品が存在しません。");
        if (productMapper.countWorks(id) > 0) {
            throw new IllegalArgumentException("作業履歴がある製品は削除できません。");
        }
        productMapper.delete(id);
    }
}
