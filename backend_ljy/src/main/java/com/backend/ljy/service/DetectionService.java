package com.backend.ljy.service;

import com.backend.ljy.dto.request.DetectTextReq;
import com.backend.ljy.dto.response.DetectRes;
import org.springframework.web.multipart.MultipartFile;

/**
 * Service interface for vulnerability detection.
 * Design for interface-based programming to allow future swap from mock to real model.
 */
public interface DetectionService {

    /**
     * Detect vulnerabilities in the provided code text.
     *
     * @param req The detection request containing code and metadata
     * @return Detection result with verdict, confidence, and details
     */
    DetectRes detect(DetectTextReq req);

    /**
     * Detect vulnerabilities in the uploaded file.
     *
     * @param file The uploaded file to analyze
     * @return Detection result with verdict, confidence, and details
     */
    DetectRes detectFile(MultipartFile file);
}
