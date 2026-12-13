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

    long countByUserUuidAndInquiryStatus(String userUuid, InquiryStatus inquiryStatus);

    long countByStoreUuidAndInquiryStatus(String storeUuid, InquiryStatus inquiryStatus);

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

    // 판매자 목록에는 임시저장 문의가 나오지 않는다
    @Query("""
            select i from InquiryEntity i
            where i.storeUuid = :storeUuid
              and i.inquiryStatus <> com.teamon5.livepick.inquiry.domain.enums.InquiryStatus.DRAFT
              and (:inquiryStatus is null or i.inquiryStatus = :inquiryStatus)
              and (:relatedOrderNo is null or i.relatedOrderNo = :relatedOrderNo)
            order by i.createdAt desc, i.id desc
            """)
    Page<InquiryEntity> findAllByStore(
            @Param("storeUuid") String storeUuid,
            @Param("inquiryStatus") InquiryStatus inquiryStatus,
            @Param("relatedOrderNo") String relatedOrderNo,
            Pageable pageable
    );

    @Query("""
            select i from InquiryEntity i
            where i.storeUuid = :storeUuid
              and i.inquiryStatus = :inquiryStatus
              and i.repliedByUserUuid = :repliedByUserUuid
            order by i.createdAt desc, i.id desc
            """)
    Page<InquiryEntity> findAllByStoreAndReplier(
            @Param("storeUuid") String storeUuid,
            @Param("inquiryStatus") InquiryStatus inquiryStatus,
            @Param("repliedByUserUuid") String repliedByUserUuid,
            Pageable pageable
    );

    @Query("""
            select i from InquiryEntity i
            where i.inquiryType = :inquiryType
              and i.inquiryStatus <> com.teamon5.livepick.inquiry.domain.enums.InquiryStatus.DRAFT
              and (:inquiryStatus is null or i.inquiryStatus = :inquiryStatus)
            order by i.createdAt desc
            """)
    Page<InquiryEntity> findAllByType(
            @Param("inquiryType") InquiryType inquiryType,
            @Param("inquiryStatus") InquiryStatus inquiryStatus,
            Pageable pageable
    );
}
