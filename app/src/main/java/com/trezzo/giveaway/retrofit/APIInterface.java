package com.trezzo.giveaway.retrofit;



import com.trezzo.giveaway.model.ModelCheckGiveaway;
import com.trezzo.giveaway.model.ModelCheckLocation;
import com.trezzo.giveaway.model.ModelCheckUser;
import com.trezzo.giveaway.model.ModelClaimHistory;
import com.trezzo.giveaway.model.ModelClaimSend;
import com.trezzo.giveaway.model.ModelCommonData;
import com.trezzo.giveaway.model.ModelCommonDistance;
import com.trezzo.giveaway.model.ModelCreateGiveaway;
import com.trezzo.giveaway.model.ModelDeductTicket;
import com.trezzo.giveaway.model.ModelFirebaseData;
import com.trezzo.giveaway.model.ModelFollowInfo;
import com.trezzo.giveaway.model.ModelFollowStatus;
import com.trezzo.giveaway.model.ModelFollowers;
import com.trezzo.giveaway.model.ModelFollowing;
import com.trezzo.giveaway.model.ModelGiveawayByLink;
import com.trezzo.giveaway.model.ModelGiveawayByUserId;
import com.trezzo.giveaway.model.ModelGiveawayComplete;
import com.trezzo.giveaway.model.ModelGiveawayContest;
import com.trezzo.giveaway.model.ModelGiveawayMessage;
import com.trezzo.giveaway.model.ModelJoinGiveAway;
import com.trezzo.giveaway.model.ModelParticipantAll;
import com.trezzo.giveaway.model.ModelParticipantOwn;
import com.trezzo.giveaway.model.ModelProfile;
import com.trezzo.giveaway.model.ModelReferral;
import com.trezzo.giveaway.model.ModelRegistration;
import com.trezzo.giveaway.model.ModelUpdateName;
import com.trezzo.giveaway.model.ModelUpdatePDF;
import com.trezzo.giveaway.model.ModelUpdateProfile;
import com.trezzo.giveaway.model.ModelUpdateQR;

import retrofit2.Call;
import retrofit2.http.Field;
import retrofit2.http.FormUrlEncoded;
import retrofit2.http.GET;
import retrofit2.http.POST;


public interface APIInterface {


    //CHECK REGISTER API
    @FormUrlEncoded
    @POST("check_user_email")
    Call<ModelCheckUser> checkuseremail(
            @Field("email_id") String emailId);

    @FormUrlEncoded
    @POST("giveaway_contest_live")
    Call<ModelGiveawayContest> giveawaycontestlist(
            @Field("page") String pageId
    );



    @POST("giveaway_contest_live")
    Call<ModelGiveawayContest> giveawaycontestlist1();

    @FormUrlEncoded
    @POST("giveaway_contest_live")
    Call<ModelGiveawayContest> giveawaycontesttype(
            @Field("filter") String filter
    );

    @FormUrlEncoded
    @POST("giveaway_leader_board")
    Call<ModelParticipantAll> participantAll(
            @Field("id") String uniqueId,
            @Field("user_id") String userId,
            @Field("page") String pageId

    );

    @FormUrlEncoded
    @POST("giveaway_my_leader_board")
    Call<ModelParticipantOwn> participantOwn(
            @Field("id") String uniqueId,
            @Field("user_id") String userId,
            @Field("page") String pageId
    );



    @FormUrlEncoded
    @POST("join_giveaway_contest")
    Call<ModelJoinGiveAway> joingiveaway(

            @Field("id") String giveawayId,
            @Field("user_id") String userId,
            @Field("prediction_code") String predictionCode,
            @Field("is_visitor") String joinGiveawayContest
    );

    @FormUrlEncoded
    @POST("invited_list")
    Call<ModelReferral> referrallist(

            @Field("user_id") String userId,
            @Field("page") String page

    );

    @FormUrlEncoded
    @POST("myprofile")
    Call<ModelProfile> myprofileApi(
            @Field("user_id") String userId
    );

    @FormUrlEncoded
    @POST("giveaway_contest_completed")
    Call<ModelGiveawayComplete> giveawaycomplete(

            @Field("filter") String filter,
             @Field("page") String page
    );

    @FormUrlEncoded
    @POST("registration")
    Call<ModelRegistration> registerApi(
            @Field("mobile_no") String mobileNo,
            @Field("email_id") String emailId,
            @Field("user_name") String userName,
            @Field("team_name") String teamName,
            @Field("invited_by") String invitedBy,
            @Field("device_id") String deviceId,
            @Field("latitude") String latitude,
            @Field("longitude") String longitude,
            @Field("state") String state,
            @Field("country") String country
    );


    @FormUrlEncoded
    @POST("update_package")
    Call<ModelUpdatePDF> updatePDF(
            @Field("user_id") String userId,
            @Field("package_name") String packageName
    );


    @FormUrlEncoded
    @POST("chk_package_limit")
    Call<ModelUpdateQR> checkQRCode(
            @Field("package_name") String packageName
    );


    @FormUrlEncoded
    @POST("update_package")
    Call<ModelUpdateQR> updateQRCode(
            @Field("package_name") String packageName
    );

    @GET("common_data")
    Call<ModelCommonData> commonData();

    @GET("common_distance")
    Call<ModelCommonDistance> commonDistance();

    @GET("firebase")
    Call<ModelFirebaseData> firebaseData();


    @FormUrlEncoded
    @POST("update_profile")
    Call<ModelUpdateProfile> updateProfile(

            @Field("user_id") String userId,
            @Field("special_buy") String specialBuy,
            @Field("claim_status") String claimStatus

    );

    @FormUrlEncoded
    @POST("update_name")
    Call<ModelUpdateName> updateName(

         @Field("user_id") String userId,
          @Field("user_name") String userName

    );

    @FormUrlEncoded
    @POST("update_profile")
    Call<ModelUpdateProfile> updateProfile2(

            @Field("user_id") String userId,
            @Field("test_value") String testValue

    );

    @FormUrlEncoded
    @POST("log_history")
    Call<ModelClaimHistory> claimHistory(

            @Field("user_id") String userId,
            @Field("page") String page

    );


    @FormUrlEncoded
    @POST("giveaway_request")
    Call<ModelClaimSend> claimSend(
            @Field("user_id") String userId,
            @Field("reward") String reward,
            @Field("to_address") String toAddress,
            @Field("giveaway_req_id") String comment
    );

    @FormUrlEncoded
    @POST("create_giveaway")
    Call<ModelCreateGiveaway> createGiveaway(
            @Field("user_id") String userID,
            @Field("name") String name,
            @Field("end_date") String endDate,
            @Field("language") String language,
            @Field("prize_value") String prizeValue,
            @Field("channel_type") String channelType,
            @Field("channel_link") String channelLink,
            @Field("winning_number") String winningNumber,
            @Field("pdf_password") String pdfPassword,
            @Field("pdf_file") String pdfFile,
            @Field("verified") String verified,
            @Field("title") String title,
            @Field("postlink") String postlink,
            @Field("conditions") String conditions,
            @Field("channel_image") String channelImage,
             @Field("is_first_time") String isFirstTime
    );

    @FormUrlEncoded
    @POST("create_giveaway")
    Call<ModelCreateGiveaway> createGiveawaySpecial(
            @Field("user_id") String userID,
            @Field("name") String name,
            @Field("end_date") String endDate,
            @Field("language") String language,
            @Field("prize_value") String prizeValue,
            @Field("channel_type") String channelType,
            @Field("channel_link") String channelLink,
            @Field("winning_number") String winningNumber,
            @Field("pdf_password") String pdfPassword,
            @Field("pdf_file") String pdfFile,
            @Field("verified") String verified,
            @Field("title") String title,
            @Field("postlink") String postlink,
            @Field("conditions") String conditions,
            @Field("channel_image") String channelImage,
            @Field("contest_type") String contestType,
            @Field("is_first_time") String isFirstTime,
            @Field("result_type") String resultType,
            @Field("user_limit") String userLimit,
            @Field("creator_winning_amount") String creatorWinning,
            @Field("giveaway_image") String giveawayImage,
            @Field("giveaway_image_ext") String giveawayImageExt
    );

    @FormUrlEncoded
    @POST("create_giveaway")
    Call<ModelCreateGiveaway> createGiveawaySuper(

            @Field("user_id") String userID,
            @Field("name") String name,
            @Field("end_date") String endDate,
            @Field("language") String language,
            @Field("prize_value") String prizeValue,
            @Field("channel_type") String channelType,
            @Field("channel_link") String channelLink,
            @Field("winning_number") String winningNumber,
            @Field("pdf_password") String pdfPassword,
            @Field("pdf_file") String pdfFile,
            @Field("verified") String verified,
            @Field("title") String title,
            @Field("postlink") String postlink,
            @Field("conditions") String conditions,
            @Field("channel_image") String channelImage,
            @Field("contest_type") String contestType,
            @Field("is_first_time") String isFirstTime,
            @Field("result_type") String resultType,
            @Field("user_limit") String userLimit,
            @Field("creator_winning_amount") String creatorWinning,
            @Field("giveaway_image") String giveawayImage,
            @Field("giveaway_image_ext") String giveawayImageExt,
            @Field("latitude") String latitude,
            @Field("longitude") String longitude,
            @Field("category") String category,
            @Field("visitor_limit") String visitor_limit,
            @Field("hint") String hintGmail

    );

    @FormUrlEncoded
    @POST("create_giveaway")
    Call<ModelCreateGiveaway> createGiveawayType(
            @Field("user_id") String userID,
            @Field("name") String name,
            @Field("end_date") String endDate,
            @Field("language") String language,
            @Field("prize_value") String prizeValue,
            @Field("channel_type") String channelType,
            @Field("channel_link") String channelLink,
            @Field("winning_number") String winningNumber,
            @Field("pdf_password") String pdfPassword,
            @Field("pdf_file") String pdfFile,
            @Field("verified") String verified,
            @Field("title") String title,
            @Field("postlink") String postlink,
            @Field("conditions") String conditions,
            @Field("channel_image") String channelImage,
            @Field("contest_type") String contestType,
            @Field("is_first_time") String isFirstTime,
            @Field("result_type") String resultType,
            @Field("user_limit") String userLimit,
            @Field("creator_winning_amount") String creatorWinning
    );



    @FormUrlEncoded
    @POST("mygiveaway_list")
    Call<ModelGiveawayContest> mygiveaway(

            @Field("user_id") String userId,
            @Field("page") String page

    );

    @FormUrlEncoded
    @POST("comment_list")
    Call<ModelGiveawayMessage> messageList(

            @Field("giveaway_id") String giveawayId
    );


    @FormUrlEncoded
    @POST("create_comments")
    Call<ModelRegistration> createComment(
            @Field("user_id") String userId,
            @Field("giveaway_id") String giveawayId,
            @Field("comment_type") String commentType,
            @Field("comment") String comment,
            @Field("image") String image,
            @Field("extension") String extension
    );

    @FormUrlEncoded
    @POST("update_reward_status")
    Call<ModelRegistration> updateEnquiryStatus(
            @Field("giveaway_id") String giveawayId,
            @Field("payment_status") String paymentStatus
    );


    @FormUrlEncoded
    @POST("joined_giveaway")
    Call<ModelGiveawayContest> joinedGiveaway(

            @Field("user_id") String userId,
            @Field("page") String page

    );


    @FormUrlEncoded
    @POST("giveaway_contest_live")
    Call<ModelGiveawayContest> giveawayCreator(
            @Field("filter") String contestType,
            @Field("page") String pageId
    );

    @FormUrlEncoded
    @POST("giveaway_contest_live_location")
    Call<ModelGiveawayContest> giveawayLocation(
            @Field("latitude") String latitude,
            @Field("longitude") String longitude,
            @Field("filter") String category,
            @Field("type") String giveawaytype
    );


    @FormUrlEncoded
    @POST("check_url")
    Call<ModelUpdatePDF> giveawayCheckURL(
            @Field("url") String contestType
    );


    @FormUrlEncoded
    @POST("myfollowers")
    Call<ModelFollowers> myfollowers(
            @Field("user_id") String userId,
            @Field("page") String pageId
    );

    @FormUrlEncoded
    @POST("myfollowing")
    Call<ModelFollowing> myfollowing(
            @Field("user_id") String userId,
            @Field("page") String pageId
    );

    @FormUrlEncoded
    @POST("follow_user")
    Call<ModelUpdatePDF> followRequest(
            @Field("follower_id") String followerId,
            @Field("following_id") String followingId
    );


    @FormUrlEncoded
    @POST("unfollow_user")
    Call<ModelUpdatePDF> unfollowRequest(
            @Field("follower_id") String followerId,
            @Field("following_id") String followingId
    );

    @FormUrlEncoded
    @POST("check_follow_status")
    Call<ModelFollowStatus> checkFollowStatus(
            @Field("follower_id") String followerId,
            @Field("following_id") String followingId
    );


    @FormUrlEncoded
    @POST("user_follow_info")
    Call<ModelFollowInfo> userFollowCount(
            @Field("user_id") String userId
    );

    @FormUrlEncoded
    @POST("update_reward_status")
    Call<ModelRegistration> updaterewardstatus(
            @Field("payment_status") String paymentstatus
    );


    @FormUrlEncoded
    @POST("check_giveaway")
    Call<ModelCheckGiveaway> checkGiveaway(
            @Field("user_id") String userId,
            @Field("channel_link") String channelLink
    );

    @FormUrlEncoded
    @POST("giveaway_detail_by_id")
    Call<ModelGiveawayByLink> giveawayByLink(
            @Field("giveaway_id") String channelLink
    );

    @FormUrlEncoded
    @POST("giveaway_detail_by_userid")
    Call<ModelGiveawayByUserId> giveawayByUserId(
            @Field("user_id") String channelLink
    );


    @GET("check_locatiom")
    Call<ModelCheckLocation> checkLocation();

    @FormUrlEncoded
    @POST("deduct_ticket")
    Call<ModelDeductTicket> deductTicket(
            @Field("user_id") String userId,
            @Field("ticket") String ticket
    );

    @FormUrlEncoded
    @POST("update_offer_id")
    Call<ModelUpdateQR> updateOfferId(
            @Field("package_name") String packageName,
            @Field("customer_name") String customerName,
            @Field("business_name") String businessName,
            @Field("visits_required") String visitsRequired,
            @Field("min_amount") String minAmount,
            @Field("reward_value") String rewardValue,
            @Field("phone_no") String phoneNo,
            @Field("email_id") String emailId,
            @Field("current_visits") String currentVisits

    );

}