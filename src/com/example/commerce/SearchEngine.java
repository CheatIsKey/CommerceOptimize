package com.example.commerce;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public class SearchEngine {
    private List<Product> sortedProducts;

    public SearchEngine(List<Product> sortedProducts) {
        this.sortedProducts = new ArrayList<>(sortedProducts);
        Collections.sort(sortedProducts, Comparator.comparing(Product::getName));
    }

    /**
     * 이진탐색 - 재귀 방식
     *
     * @param productName : 검색할 상품명
     * @return : 찾은 상품 또는 null (존재하지 않거나 부분 일치인 경우)
     */
    public Product binarySearchRecursive(String productName) {
        if (productName == null || productName.isBlank()) {
            return null;
        }
        return binarySearchRecursive(productName, 0, sortedProducts.size() - 1);
    }

    /**
     * 이진탐색 - 재귀 방식
     * 정확히 일치하는 상품명만 검색
     *
     * @param productName : 검색할 상품명
     * @param left        : 탐색 범위 왼쪽 인덱스
     * @param right       : 탐색 범위 오른쪽 인덱스
     * @return : 찾은 상품 또는 null
     */
    public Product binarySearchRecursive(String productName, int left, int right) {
        int mid = (left + right) / 2;

        Product product = sortedProducts.get(mid);

        int comparison = productName.compareTo(product.getName());

        if (comparison == 0) {
            return product;
        } else if (comparison < 0) {
            return binarySearchRecursive(productName, left, mid - 1);
        } else {
            return binarySearchRecursive(productName, mid + 1, right);
        }
    }

    /**
     * 이진탐색 - 반복문 방식
     * 정확히 일치하는 상품명만 검색
     *
     * @param productName : 검색할 상품명
     * @return : 찾은 상품 또는 null (존재하지 않거나 부분 일치인 경우)
     */
    public Product binarySearchIterative(String productName) {
        int left = 0;
        int right = sortedProducts.size() - 1;

        while (left <= right) {
            int mid = (left + right) / 2;

            Product product = sortedProducts.get(mid);
            int comparison = productName.compareTo(product.getName());

            if (comparison == 0) {
                return product;
            } else if (comparison < 0) {
                right = mid - 1;
            } else {
                left = mid + 1;
            }
        }

        return null;
    }

    public Product linearSearch(String name) {
        if (name == null || name.isEmpty()) {
            return null;
        }

        for (Product product : sortedProducts) {
            if (product.getName().equals(name)) {
                return product;
            }
        }

        return null;
    }
}