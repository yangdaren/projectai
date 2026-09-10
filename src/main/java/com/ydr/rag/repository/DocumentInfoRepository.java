package com.ydr.rag.repository;

import com.ydr.rag.entity.DocumentInfoEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * 文档信息数据访问层
 * @author ydr
 */
@Repository
public interface DocumentInfoRepository extends JpaRepository<DocumentInfoEntity, String> {
}
