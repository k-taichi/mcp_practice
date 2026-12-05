package com.ktai.mcp.service;

import org.springframework.stereotype.Service;

import java.util.Locale;

@Service
public class ServiceStatusServiceImpl implements ServiceStatusService {

    @Override
    public String getServiceStatus(String serviceName) {
        return switch (serviceName.strip().toLowerCase(Locale.ROOT)) {
            case "vpn" -> "VPN｜10:24時点で一部障害。復旧までは社内Webポータルを利用してください。";
            case "会議室予約" -> "会議室予約｜10:24時点で正常稼働。通常どおり予約できます。";
            case "経費精算" -> "経費精算｜10:24時点でメンテナンス中。11:00に再開予定です。";
            default -> "対象サービスを確認できません。対応サービスはVPN・会議室予約・経費精算です。";
        };
    }
}
