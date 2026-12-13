package com.teamon5.livepick.inquiry.infrastructure.mysql.entity;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@EqualsAndHashCode
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
public class InquiryAttachmentId implements Serializable {

    private Long inquiryId;
    private Long mediaId;
}
