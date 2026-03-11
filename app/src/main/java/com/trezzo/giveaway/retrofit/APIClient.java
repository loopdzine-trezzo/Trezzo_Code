package com.trezzo.giveaway.retrofit;



import com.trezzo.giveaway.BuildConfig;

import okhttp3.OkHttpClient;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class APIClient {

    private static APIClient instance;
    private Retrofit retrofit;
    //    private static final String BASEURL = "https://jsonplaceholder.typicode.com/";
    private static final String BASEURL = BuildConfig.PRODUCATIONURL;

    private APIClient() {
        OkHttpClient httpClient = new OkHttpClient.Builder().build();

        retrofit = new Retrofit.Builder()
                .baseUrl(BASEURL)
                .addConverterFactory(GsonConverterFactory.create())
                .client(httpClient)
                .build();
    }
    public static synchronized APIClient getInstance(){
        if (instance == null){
            instance = new APIClient();
        }
        return instance;
    }

    public APIInterface getApi(){
        return retrofit.create(APIInterface.class);
    }



}