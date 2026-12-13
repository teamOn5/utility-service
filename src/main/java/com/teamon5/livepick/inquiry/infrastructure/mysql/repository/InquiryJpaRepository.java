package com.teamon5.livepick.inquiry.infrastructure.mysql.repository;

import com.teamon5.livepick.inquiry.domain.enums.InquiryStatus;
import com.teamon5.livepick.inquiry.domain.enums.InquiryType;
import com.teamon5.livepick.inquiry.infrastructure.mysql.entity.InquiryEntity;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface InquiryJpaRepository extends JpaRepository<InquiryEntity, Long> {

    Optional<InquiryEntity> findByPublicId(String publicId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select i from InquiryEntity i where i.publicId = :publicId")
    Optional<InquiryEntity> findByPublicIdForUpdate(@Param("publicId") String publicId);

    Optional<InquiryEntity> findFirstByInquiryNoStartingWithOrderByInquiryNoDesc(String inquiryNoPrefix);

    long countByUserUuidAndStatus(String userUuid, InquiryStatus status);

    long countByStoreUuidAndStatus(String storeUuid, InquiryStatus status);

    @Query("""
            select i from InquiryEntity i
            where i.userUuid = :userUuid
              and (:relatedOrderNo is null or i.relatedOrderNo = :relatedOrderNo)
            order by i.createdAt desc, i.id desc
            """)
    Page<InquiryEntity> findAllByUser(
            @Param("userUuid") String userUuid,
            @Param("relatedOrderNo") String relatedOrderNo,
            Pageable pageable
    );

    @Query("""
            select i from InquiryEntity i
            where i.storeUuid = :storeUuid
              and i.status <> com.teamon5.livepick.inquiry.domain.enums.InquiryStatus.DRAFT
              and (:status is null or i.status = :status)
              and (:relatedOrderNo is null or i.relatedOrderNo = :relatedOrderNo)
            order by i.createdAt desc, i.id desc
            """)
    Page<InquiryEntity> findAllByStore(
            @Param("storeUuid") String storeUuid,
            @Param("status") InquiryStatus status,
            @Param("relatedOrderNo") String relatedOrderNo,
            Pageable pageable
    );

    @Query("""
            select i from InquiryEntity i
            where i.storeUuid = :storeUuid
              and i.status = :status
              and i.repliedByUserUuid = :repliedByUserUuid
            order by i.createdAt desc, i.id desc
            """)
    Page<InquiryEntity> findAllByStoreAndReplier(
            @Param("storeUuid") String storeUuid,
            @Param("status") InquiryStatus status,
            @Param("repliedByUserUuid") String repliedByUserUuid,
            Pageable pageable
    );

    @Query("""
            select i from InquiryEntity i
            where i.inquiryType = :inquiryType
              and i.status <> com.teamon5.livepick.inquiry.domain.enums.InquiryStatus.DRAFT
              and (:status is null or i.status = :status)
            order by i.createdAt desc
            """)
    Page<InquiryEntity> findAllByType(
            @Param("inquiryType") InquiryType inquiryType,
            @Param("status") InquiryStatus status,
            Pageable pageable
    );
}
