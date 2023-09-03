package com.roshine.adp.security.util;

import com.roshine.adp.security.domain.User;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.io.Serializable;
import java.util.*;

/**
 * @author roshine
 * @version 1.0.0
 * @date 2020-06-07 2:50
 * @Description
 */
@Slf4j
public class JwtTokenUtils implements Serializable {

    private static final long serialVersionUID = 4039459967017895614L;

    private static final String CLAIM_KEY_USERNAME = "username";
    private static final String CLAIM_KEY_PASSWORD = "password";
    private static final String CLAIM_KEY_CREATED = "created";
    private static final String CLAIMS_ROLE = "role";
    private static final String CLAIMS_AUTHORITY = "authority";

    /**
     * 从token中获取用户名
     *
     * @param token
     * @return
     */
    public static String getUsernameFromToken(String token) {
        String username;
        try {
            final Claims claims = getClaimsFromToken(token);
            username = (String) claims.get(CLAIM_KEY_USERNAME);
        } catch (Exception e) {
            username = null;
            log.error("从token解析claims对象失败, {}", e);
        }
        return username;
    }

    public static String getPasswordFromToken(String token) {
        String password;
        try {
            final Claims claims = getClaimsFromToken(token);
            password = (String) claims.get(CLAIM_KEY_PASSWORD);
        }catch (Exception e) {
            password = null;
            log.error("从token解析claims对象失败, {}", e);
        }
        return password;
    }

    /**
     * 从token中获取用户角色
     *
     * @param token
     * @return
     */
    public static Collection<GrantedAuthority> getRolesFromToken(String token){
        List<HashMap<String, String>> roleList = (List<HashMap<String, String>>)getClaimsFromToken(token).get(CLAIMS_ROLE);
        List<GrantedAuthority> authorities = new ArrayList<>();
        roleList.stream().map(item -> item.get(CLAIMS_AUTHORITY)).forEach(item -> authorities.add(new SimpleGrantedAuthority(item)));
        return authorities;
    }

    /**
     * 从token中获取token创建时间
     *
     * @param token
     * @return
     */
    public static Date getCreatedDateFromToken(String token) {
        Date created;
        try {
            final Claims claims = getClaimsFromToken(token);
            created = new Date((Long) claims.get(CLAIM_KEY_CREATED));
        } catch (Exception e) {
            created = null;
        }
        return created;
    }

    /**
     * 从token中获取过期时间
     *
     * @param token
     * @return
     */
    public static Date getExpirationDateFromToken(String token) {
        Date expiration;
        try {
            final Claims claims = getClaimsFromToken(token);
            expiration = claims.getExpiration();
        } catch (Exception e) {
            expiration = null;
        }
        return expiration;
    }

    /**
     * 从token中获取claims
     *
     * @param token
     * @return
     */
    public static Claims getClaimsFromToken(String token) {
        Claims claims;
        try {
            claims = Jwts.parser()
                    .setSigningKey("test_key")
                    .parseClaimsJws(token)
                    .getBody();
        } catch (ExpiredJwtException e) {
            return e.getClaims();
        }
        return claims;
    }

    /**
     * 设置过期时间
     * @return
     */
    private static Date generateExpirationDate() {
        return new Date(System.currentTimeMillis() + 432_000_000);
    }

    /**
     * 验证token是否过期
     *
     * @param token
     * @return false未过期 true过期
     */
    public static Boolean isTokenExpired(String token) {
        final Date expiration = getExpirationDateFromToken(token);
        return expiration.before(new Date());
    }

    /**
     *
     *
     * @param created
     * @param lastPasswordReset
     * @return
     */
    private static Boolean isCreatedBeforeLastPasswordReset(Date created, Date lastPasswordReset) {
        return (lastPasswordReset != null && created.before(lastPasswordReset));
    }

    /**
     * 生成token
     *
     * @param userDetails
     * @return
     */
    public static String generateToken(UserDetails userDetails) {
        Map<String, Object> claims = new HashMap<>();
        claims.put(CLAIMS_ROLE, userDetails.getAuthorities());
        claims.put(CLAIM_KEY_USERNAME, userDetails.getUsername());
        claims.put(CLAIM_KEY_PASSWORD, userDetails.getPassword());
        claims.put(CLAIM_KEY_CREATED, new Date());
        return generateToken(claims);
    }

    /**
     * 生成token
     *
     * @param claims
     * @return
     */
    public static String generateToken(Map<String, Object> claims) {
        return Jwts.builder()
                .setClaims(claims)
                .setExpiration(generateExpirationDate())
                .signWith(SignatureAlgorithm.HS512, "test_key")
                .compact();
    }

    /**
     *
     *
     * @param token
     * @return
     */
    public static Boolean canTokenBeRefreshed(String token) {
        return !isTokenExpired(token);
    }

    /**
     * 生成refreshToken
     *
     * @param token
     * @return
     */
    public static String refreshToken(String token) {
        String refreshedToken;
        try {
            final Claims claims = getClaimsFromToken(token);
            claims.put(CLAIM_KEY_CREATED, new Date());
            refreshedToken = generateToken(claims);
        } catch (Exception e) {
            refreshedToken = null;
            log.error("换取新token失败, {}", e);
        }
        return refreshedToken;
    }

    /**
     * 校验token
     *
     * @param token
     * @param userDetails
     * @return
     */
    public static Boolean validateToken(String token, UserDetails userDetails) {
        User user = (User) userDetails;
        final String username = getUsernameFromToken(token);
        final String password = getPasswordFromToken(token);
        return (username.equals(user.getUsername()) && password.equals(user.getPassword()) && !isTokenExpired(token));
    }
}
