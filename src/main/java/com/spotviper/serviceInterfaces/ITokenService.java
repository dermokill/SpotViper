package com.spotviper.serviceInterfaces;

import java.util.Collection;

public interface ITokenService {

    public String issueAccessToken(String subject, Collection<String> roles);
}
