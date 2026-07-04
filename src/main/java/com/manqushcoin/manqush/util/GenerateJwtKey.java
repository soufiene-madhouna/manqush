package com.manqushcoin.manqush.util;
import io.jsonwebtoken.Jwts;
import java.util.Base64;

public class GenerateJwtKey {
	public static void main(String[] args) {
        var secureKey = Jwts.SIG.HS256.key().build();
        String base64Key = Base64.getEncoder().encodeToString(secureKey.getEncoded());
        System.out.println("Clé JWT sécurisée pour application.properties:");
        System.out.println("soufiene.app.jwtSecret=" + base64Key);
    }
}
