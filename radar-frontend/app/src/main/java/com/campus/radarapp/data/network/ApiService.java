package com.campus.radarapp.data.network;

import com.campus.radarapp.data.model.ActivateRequest;
import com.campus.radarapp.data.model.AuthResponse;
import com.campus.radarapp.data.model.DecisionRequest;
import com.campus.radarapp.data.model.JoinRequestResponse;
import com.campus.radarapp.data.model.LocationResponse;
import com.campus.radarapp.data.model.LoginRequest;
import com.campus.radarapp.data.model.PasswordRequest;
import com.campus.radarapp.data.model.RegisterRequest;
import com.campus.radarapp.data.model.ReportRequest;
import com.campus.radarapp.data.model.SlotRequest;
import com.campus.radarapp.data.model.SlotResponse;
import com.campus.radarapp.data.model.UserResponse;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.Path;

/** Reflet exact des endpoints du backend Spring Boot. */
public interface ApiService {

    // ---- Auth (publics) ----
    @POST("api/auth/register")
    Call<UserResponse> register(@Body RegisterRequest body);

    @POST("api/auth/login")
    Call<AuthResponse> login(@Body LoginRequest body);

    @POST("api/auth/status")
    Call<UserResponse> status(@Body LoginRequest body);

    @POST("api/auth/activate")
    Call<Void> activate(@Body ActivateRequest body);

    // ---- Profil ----
    @GET("api/me")
    Call<UserResponse> me();

    @PUT("api/me/password")
    Call<Void> changePassword(@Body PasswordRequest body);

    // ---- Créneaux ----
    @GET("api/slots")
    Call<List<SlotResponse>> slots();

    @GET("api/slots/{id}")
    Call<SlotResponse> slot(@Path("id") String id);

    @POST("api/slots")
    Call<SlotResponse> createSlot(@Body SlotRequest body);

    @PUT("api/slots/{id}")
    Call<SlotResponse> updateSlot(@Path("id") String id, @Body SlotRequest body);

    @DELETE("api/slots/{id}")
    Call<Void> cancelSlot(@Path("id") String id);

    @GET("api/locations")
    Call<List<LocationResponse>> locations();

    // ---- Demandes de participation ----
    @POST("api/slots/{slotId}/join-requests")
    Call<JoinRequestResponse> requestToJoin(@Path("slotId") String slotId);

    @GET("api/slots/{slotId}/join-requests")
    Call<List<JoinRequestResponse>> joinRequests(@Path("slotId") String slotId);

    @DELETE("api/join-requests/{id}")
    Call<Void> cancelJoinRequest(@Path("id") String id);

    @POST("api/join-requests/{id}/decision")
    Call<JoinRequestResponse> decide(@Path("id") String id, @Body DecisionRequest body);

    // ---- Modération ----
    @POST("api/blocks/{userId}")
    Call<Void> block(@Path("userId") String userId);

    @DELETE("api/blocks/{userId}")
    Call<Void> unblock(@Path("userId") String userId);

    @POST("api/reports")
    Call<Void> report(@Body ReportRequest body);
}
