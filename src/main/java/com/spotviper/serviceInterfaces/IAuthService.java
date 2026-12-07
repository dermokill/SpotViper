package com.spotviper.serviceInterfaces;

import com.spotviper.requestsdto.LoginRequest;
import com.spotviper.requestsdto.RegisterArtistRequest;
import com.spotviper.requestsdto.RegisterUserRequest;
import com.spotviper.responsesdto.AuthResponse;

public interface IAuthService {

    public AuthResponse registerUser(RegisterUserRequest request);

    public AuthResponse registerArtist(RegisterArtistRequest request);

    public AuthResponse login(LoginRequest request);
}
