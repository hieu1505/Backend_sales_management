package com.example.Backend_sales_management.repository;

import com.example.Backend_sales_management.entity.Sale;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface SaleRepository extends JpaRepository<Sale, Long> {
    @Query("""
            select s
            from Sale s
            where s.createdBy.username = :username
              and (
                :search is null or :search = '' or
                lower(s.saleCode) like lower(concat('%', :search, '%')) or
                lower(coalesce(s.customerName, '')) like lower(concat('%', :search, '%'))
              )
            order by s.createdAt desc
            """)
    Page<Sale> findMySales(@Param("username") String username,
                           @Param("search") String search,
                           Pageable pageable);

    @Query("""
            select s
            from Sale s
            where :search is null or :search = '' or
                lower(s.saleCode) like lower(concat('%', :search, '%')) or
                lower(coalesce(s.customerName, '')) like lower(concat('%', :search, '%')) or
                lower(s.createdBy.username) like lower(concat('%', :search, '%'))
            order by s.createdAt desc
            """)
    Page<Sale> findAllSales(@Param("search") String search, Pageable pageable);
}
