package utils;

import com.twilio.Twilio;
import com.twilio.rest.api.v2010.account.Message;
import com.twilio.type.PhoneNumber;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.*;

public class OTPUtils {

    private static final Map<String, String> otpMap = new HashMap<>();
    private static final Random rand = new Random();

    // Toggle these before deployment
    private static final boolean USE_TWILIO = false;

    // Twilio credentials
    private static final String TW_SID = "YOUR_TWILIO_SID";
    private static final String TW_TOKEN = "YOUR_TWILIO_AUTH_TOKEN";
    private static final String TW_FROM = "+YOUR_TWILIO_PHONE";

    public static String generateAndSendOTP(String phoneNumber) {
        String otp = String.format("%06d", rand.nextInt(1_000_000));
        otpMap.put(phoneNumber, otp);
        boolean sent = false;
        try {
            if (USE_TWILIO) {
                sent = sendViaTwilio(phoneNumber, otp);
            }else {
                System.out.println("[SIM] OTP for " + phoneNumber + " = " + otp);
                sent = true;
            }
            if (!sent) {
                System.err.println("Failed to send OTP to " + phoneNumber);
                return null;
            }
            return otp;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
    public static boolean verifyOTP(String phoneNumber, String enteredOTP) {
        return otpMap.containsKey(phoneNumber) && otpMap.get(phoneNumber).equals(enteredOTP);
    }
    // ----------------------
    // TWILIO SMS Integration                                
    // ----------------------
    private static boolean sendViaTwilio(String to, String otp) {
        try {
            Twilio.init(TW_SID, TW_TOKEN);

            Message message = Message.creator(
                    new PhoneNumber(to),
                    new PhoneNumber(TW_FROM),
                    "Your OTP is: " + otp
            ).create();
            System.out.println("Twilio SMS sent: SID=" + message.getSid());
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

}
