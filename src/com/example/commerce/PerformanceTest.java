package com.example.commerce;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class PerformanceTest {
    private static final int DEFAULT_PRODUCT_COUNT = 10_000;
    private static final int DEFAULT_SEARCH_COUNT = 1_000;
    private static final Random random = new Random();

    /**
     * 대용량 Mock 상품 데이터 생성
     * 상품명 형식: "Product_0001", "Product_0002", ... "Product_10000"
     *
     * @param count : 생성할 상품 개수
     * @return : 생성된 상품 목록
     */
    public List<Product> generateRandomProducts(int count) {
        List<Product> products = new ArrayList<>();

        for (int i = 1; i <= count; i++) {
            String name = String.format("Product_%04d", i);
            int price = (random.nextInt(100) + 1) * 10000;
            int stock = random.nextInt(100) + 1;
            String description = "테스트 상품 " + i;

            products.add(new Product(name, price, stock, description));
        }

        System.out.printf("상품 %,d개 생성 완료%n", count);
        return products;
    }

    private String[] generateRandomSearch(int productCnt, int searchCnt) {
        String[] search = new String[searchCnt];

        for (int i = 0; i < searchCnt; i++) {
            int randomNum = random.nextInt(productCnt) + 1;
            search[i] = String.format("Product_%04d", randomNum);
        }

        return search;
    }

    /**
     * 완전탐색 vs 이진탐색 1000회 반복 테스트
     */
    public void compareSearchPerformance() {
        compareSearchPerformance(DEFAULT_PRODUCT_COUNT, DEFAULT_SEARCH_COUNT);
    }

    private long measureLinearSearch(SearchEngine searchEngine, String[] search) {
        long startTime = System.nanoTime();

        for (String s : search) {
            searchEngine.binarySearchRecursive(s);
        }

        long endTime = System.nanoTime();
        return endTime - startTime;
    }

    private long measureBinarySearchRecursive(SearchEngine searchEngine, String[] search) {
        long startTime = System.nanoTime();

        for (String s : search) {
            searchEngine.binarySearchRecursive(s);
        }

        long endTime = System.nanoTime();
        return endTime - startTime;
    }

    private long measureBinarySearchIterative(SearchEngine searchEngine, String[] search) {
        long startTime = System.nanoTime();

        for (String s : search) {
            searchEngine.binarySearchIterative(s);
        }

        long endTime = System.nanoTime();
        return endTime - startTime;
    }

    public void compareSearchPerformance(int productCnt, int searchCnt) {
//        Mock 데이터 생성
        List<Product> products = generateRandomProducts(productCnt);
//        SearchEngine 생성
        SearchEngine searchEngine = new SearchEngine(products);

//        랜덤 검색어 생성
        String[] search = generateRandomSearch(productCnt, searchCnt);

        System.out.println("\n[검색 성능 비교 테스트]");
        System.out.printf("검색 횟수: %,d회%n", searchCnt);

//        JVM 워밍업
        wareUp(searchEngine, search);

        // 완전탐색 시간 측정
        long linearTime = measureLinearSearch(searchEngine, search);
        double linearTimeMs = linearTime / 1_000_000.0;
        int avgLinearComparison = productCnt / 2;

        System.out.println("\n완전탐색 결과: ");
        System.out.printf("- 실행시간: %,d ns (%.3f ms)%n", linearTime, linearTimeMs);
        System.out.printf("- 평균 비교횟수: 약 %,d회%n", avgLinearComparison);
        System.out.printf("- 최악 비교횟수: %,d회%n", productCnt);

        // 이진탐색 시간 측정
        long binaryRecursiveTime = measureBinarySearchRecursive(searchEngine, search);
        double binaryRecursiveTimeMs = binaryRecursiveTime / 1_000_000.0;

        long binaryIterativeTime = measureBinarySearchIterative(searchEngine, search);
        double binaryIterativeTimeMs = binaryIterativeTime / 1_000_000.0;

        int maxBinaryComparisons = (int) Math.ceil(Math.log(productCnt) / Math.log(2));

        System.out.println("\n이진탐색 결과 (재귀 방식):");
        System.out.printf("- 실행시간: %,d ns (%.3f ms)%n", binaryRecursiveTime, binaryRecursiveTimeMs);
        System.out.printf("- 평균 비교횟수: 약 %d회%n", maxBinaryComparisons);
        System.out.printf("- 최악 비교횟수: %d회%n", maxBinaryComparisons);

        System.out.println("\n이진탐색 결과 (반복문 방식):");
        System.out.printf("- 실행시간: %,d ns (%.3f ms)%n", binaryIterativeTime, binaryIterativeTimeMs);
        System.out.printf("- 평균 비교횟수: 약 %d회%n", maxBinaryComparisons);
        System.out.printf("- 최악 비교횟수: %d회%n", maxBinaryComparisons);

//       성능 향상 비율 계산
        long avgBinaryTime = (binaryRecursiveTime + binaryIterativeTime) / 2;
        long improvement = linearTime / Math.max(avgBinaryTime, 1);

        System.out.println("\n========================================");
        System.out.printf("성능 향상: %d배 빨라짐!%n", improvement);
        System.out.println("========================================");

//        단일 검색 상세 비교
        printSingleSearchComparison(searchEngine, productCnt);
    }

    private void wareUp(SearchEngine searchEngine, String[] search) {
        for (int i = 0; i < Math.min(100, search.length); i++) {
            searchEngine.linearSearch(search[i]);
            searchEngine.binarySearchRecursive(search[i]);
            searchEngine.binarySearchRecursive(search[i]);
        }
    }

    private void printSingleSearchComparison(SearchEngine searchEngine, int productCount) {
        String search = String.format("Product_%04d", productCount / 2);

        System.out.println("\n[단일 검색 상세 비교]");
        System.out.printf("검색어: \"%s\"%n", search);

//        완전탐색 단일 검색
        long linearStart = System.nanoTime();
        Product linearResult = searchEngine.linearSearch(search);
        long linearEnd = System.nanoTime();
        long linearSingleTime = linearEnd - linearStart;

        System.out.println("\n완전탐색 결과:");
        System.out.printf("- 실행시간: %,d ns (%.3f us)%n", linearSingleTime, linearSingleTime / 1000.0);
        if (linearResult != null) {
            System.out.printf("- 결과: %s | %,d원 | 재고: %d개%n",
                    linearResult.getName(),
                    linearResult.getPrice(),
                    linearResult.getStock());
        }

//        이진탐색 단일 검색 (반복문)
        long binaryStart = System.nanoTime();
        Product binaryResult = searchEngine.binarySearchIterative(search);
        long binaryEnd = System.nanoTime();
        long binarySingleTime = binaryEnd - binaryStart;

        System.out.println("\n이진탐색 결과:");
        System.out.printf("- 실행시간: %,d ns (%.3f us)%n", binarySingleTime, binarySingleTime / 1000.0);
        if (binaryResult != null) {
            System.out.printf("- 결과: %s | %,d원 | 재고: %d개%n",
                    binaryResult.getName(),
                    binaryResult.getPrice(),
                    binaryResult.getStock());
        }

    }

    public static void run() {
        PerformanceTest performanceTest = new PerformanceTest();
        performanceTest.compareSearchPerformance();
    }

    public static void main(String[] args) {
        run();
    }
}

