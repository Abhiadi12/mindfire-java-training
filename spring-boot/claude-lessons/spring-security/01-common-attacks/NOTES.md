# Spring Security 01: Common Attacks

> **Why this lesson comes first:** Spring Security is a set of defences. You can't understand a defence until you've seen the attack it stops. This lesson covers 4 things: **CSRF, XSS, CORS, SQL Injection**.

| # | Name | Type | Who is fooled | Defence |
|---|------|------|---------------|---------|
| 1 | CSRF | Attack | The **browser** (sends your cookie for the attacker) | CSRF token + no state change on GET |
| 2 | XSS | Attack | The **browser** (runs attacker's script as yours) | Escape output (`th:text`), HttpOnly cookies |
| 3 | CORS | **Browser security rule**, not an attack | - | Server allows specific origins only |
| 4 | SQL Injection | Attack | The **database** (runs attacker's input as SQL) | Parameterized queries |

---

## 0. Setup used in the demo

```java
http.sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.IF_REQUIRED))
    .authorizeHttpRequests(auth -> auth.anyRequest().authenticated())
    .formLogin(Customizer.withDefaults());
```

- **Stateful (session-based) auth:** after login, the server creates an `HttpSession` and sends a **`JSESSIONID` cookie**.
- The browser then **automatically attaches that cookie to every request to that site**, *no matter which page started the request*. Keep this in mind, because it's the root cause of CSRF.
- Just adding `spring-boot-starter-security` makes **every endpoint require login** ("secure by default").

---

## 1. CSRF: Cross-Site Request Forgery

**Definition:** Tricks an **already-logged-in** user's browser into sending an unwanted request to a site where they are authenticated.

**Applies when:** the app uses **sessions/cookies** (stateful). Pure token APIs (JWT in the `Authorization` header) are mostly not affected, because the browser doesn't add that header by itself.

### Attack flow (video demo)
1. User logs in to `localhost:8080` and gets the `JSESSIONID` cookie.
2. Attacker sends a link to a page with:
   ```html
   <a href="http://localhost:8080/transfer?amount=1000&to=attacker">
       <button>Claim My Money</button>
   </a>
   ```
3. User clicks. **The browser attaches the JSESSIONID cookie.** The server sees a valid session, so the money moves.

The attacker never sees the cookie. They don't need to: **the browser uses it for them.**

### Defence: CSRF token (Synchronizer Token Pattern)
- On session creation the server generates a **random token** and stores it in the session.
- Our **own forms** include it as a hidden field: `<input type="hidden" name="_csrf" value="...">`
- For each state-changing request, `CsrfFilter` compares the request's token with the session's one. **Missing or wrong means 403.**
- The attacker's page **can't read** our page to get the token (Same-Origin Policy), so it can't forge the request.

### ⚠️ Mentor notes (beyond the video, and important in interviews)
1. **Spring's CSRF check only covers unsafe methods: POST, PUT, PATCH, DELETE.** GET, HEAD, OPTIONS and TRACE are skipped.
   So the video's `GET /transfer` attack **still works even with CSRF protection on** (verified in this repo).
   **Rule: never change state with GET.** The CSRF token only helps if you follow this rule.
2. CSRF is **on by default** in Spring Security. Many tutorials write `csrf(c -> c.disable())`. That's OK **only** for stateless APIs (JWT, no cookies). Never do it for a session/cookie app.
3. In Thymeleaf, use **`th:action="@{/url}"`**, not plain `action="/url"`. Only `th:action` auto-adds the `_csrf` field. A plain `action` gives you a 403.
4. Extra layer: **`SameSite` cookies** (`Lax`/`Strict`) stop browsers from sending cookies on cross-site POSTs. But `Lax` still sends them on top-level GET link clicks, which is again why GET must be safe.

---

## 2. XSS: Cross-Site Scripting

**Definition:** The attacker gets **their JavaScript to run in other users' browsers**, inside *your* site's page.
Typical place: a comments section. Goals: **steal sessions** or **deface** the site.

### Demo (Stored XSS)
- `POST /comment` saves the comment **without sanitizing**.
- `GET /xss` renders all comments with **`th:utext`** (unescaped).
- Attacker posts:
  ```html
  <script>alert("XSS Attack")</script>
  ```
  It's now stored, and it **runs for every user** who opens the page.
- Worse payload, sending the victim's cookies to the attacker:
  ```html
  <script>fetch('http://localhost:8080/steal?cookie=' + document.cookie);</script>
  ```
  With a stolen `JSESSIONID`, the attacker can **act inside the victim's session**.

`@Controller` (not `@RestController`): returning `"xss"` means "render `templates/xss.html`".

### Defence
- **Escape output:** turn special characters into HTML entities, so `<` becomes `&lt;` and `>` becomes `&gt;`. The browser **shows** the script as text instead of **running** it.
  - Thymeleaf: **`th:text` escapes** (safe default). **`th:utext` does not** (unescaped, dangerous).
- **Validate input** before storing and rendering (length, allowed characters, etc.).

### ⚠️ Mentor notes
1. **`JSESSIONID` is `HttpOnly`** (verified: `Set-Cookie: JSESSIONID=...; Path=/; HttpOnly`). JavaScript **can't read** it, so `document.cookie` won't contain it.
   The video's cookie theft only works on cookies **without** HttpOnly. The demo app sets a fake `ui_token` cookie without HttpOnly to show that. **Lesson: always put session/auth cookies behind HttpOnly.**
   But HttpOnly doesn't make XSS harmless: the script can still **make requests as the user** (it runs on your origin, so it can even read the CSRF token). **XSS defeats CSRF protection.**
2. Types: **Stored** (saved in DB, as in this demo), **Reflected** (payload in the URL, echoed back), **DOM-based** (only in frontend JS).
3. Extra layer: a **Content-Security-Policy** header (e.g. `script-src 'self'`) tells the browser not to run inline scripts.
4. Fix XSS on **output** (escape when rendering), not by mangling input. The same data may go to HTML, JSON, CSV, etc., and each needs different escaping.

---

## 3. CORS: Cross-Origin Resource Sharing

**Not an attack.** It's a **browser security feature**: a web page's JavaScript can't read responses from a **different origin** unless that server allows it.

**Origin = protocol + domain + port.** Change any one and it's a different origin:

| Client | Server | Same origin? | Why |
|--------|--------|--------------|-----|
| `http://localhost:8080` | `https://localhost:8080` | ❌ | protocol differs |
| `https://localhost:8080` | `https://localhost:9090` | ❌ | port differs |
| `https://sub.localhost:9090` | `https://localhost:9090` | ❌ | domain differs |

For cross-origin calls the **server** must allow it by sending headers like **`Access-Control-Allow-Origin`**.

### Spring Security config
```java
.cors(cors -> cors.configurationSource(request -> {
    CorsConfiguration config = new CorsConfiguration();
    config.setAllowedOrigins(List.of("https://sub.localhost:9090")); // trusted frontend
    config.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE"));
    config.setAllowedHeaders(List.of("Authorization", "Content-Type"));
    config.setAllowCredentials(true);   // allow cookies cross-origin
    return config;
}))
```

### ⚠️ Mentor notes
1. **Preflight:** for "non-simple" requests (PUT/DELETE, JSON content-type, custom headers), the browser first sends an **`OPTIONS`** request asking "may I?". The real request is sent only if the answer allows it.
2. `allowCredentials(true)` **can't** be combined with origin `"*"`. You must list exact origins.
3. Verified in this repo: a request with a **disallowed `Origin`** gets **403** from Spring's CORS filter. The allowed origin gets `Access-Control-Allow-Origin` back.
4. **CORS ≠ CSRF protection.** A link click or a form submit isn't blocked by CORS. CORS only controls whether **JS can read** the cross-origin response.
5. Same-**origin** ≠ same-**site**. `localhost:8080` and `localhost:9090` are different *origins* but the same *site* (ports are ignored), so `SameSite` cookies are still sent between them.

---

## 4. SQL Injection

**Definition:** The attacker puts **SQL syntax into a user input field** and changes the meaning of your query.

### Vulnerable code (string concatenation)
```java
String sql = "SELECT * FROM user_details WHERE user_name = '" + name + "'";
entityManager.createNativeQuery(sql, UserDetails.class).getResultList();
```
Input `' OR '1'='1` turns it into:
```sql
SELECT * FROM user_details WHERE user_name = '' OR '1'='1'   -- always true → ALL rows
```
Result: `/find?name=' OR '1'='1` returns **every user** (AA and BB).

### Defence: parameterized query
```java
String sql = "SELECT * FROM user_details WHERE user_name = :name";
entityManager.createNativeQuery(sql, UserDetails.class)
             .setParameter("name", name)
             .getResultList();
```
The query **structure** goes to the DB first and the value is bound later as **pure data**. The input is never parsed as SQL, so the same input returns `[]`.

### ⚠️ Mentor notes
1. Spring Data JPA derived methods (`findByName`), JPQL with `:params`, and `JdbcTemplate` with `?` are **all parameterized**. Injection mostly happens when someone **concatenates strings** into native or JPQL queries.
2. You **can't** parameterize identifiers (table/column names, `ORDER BY` column). For those, **whitelist** allowed values.
3. Least privilege: the app's DB user shouldn't be able to `DROP TABLE`.
4. Don't name your entity `UserDetails` in a security project: it clashes with Spring Security's `UserDetails` interface (next lessons). The repo uses `AppUser`.

---

## Interview quick-fire

- **CSRF vs XSS?** CSRF: attacker makes *your browser send* a request (can't read the response). XSS: attacker *runs code in your page* (can do anything you can, including reading CSRF tokens).
- **Does a JWT-in-header API need CSRF protection?** Generally no, since the browser doesn't attach the header automatically. If the JWT is stored **in a cookie**, then yes.
- **Why does Spring skip CSRF checks for GET?** GET is supposed to be "safe" (read-only), per the HTTP spec.
- **Is CORS a server-side protection?** It's enforced by the **browser**. Postman/curl ignore it. The server only *declares* who's allowed.
- **`th:text` vs `th:utext`?** Escaped vs unescaped. Default to `th:text`.
- **How do you prevent SQL injection in Spring?** Parameterized queries / JPA / `JdbcTemplate` placeholders. Never concatenate.

---

## Try it yourself (code in this folder)

> Port 8080 must be free (stop any other app you have running, e.g. from IntelliJ).

```bash
./mvnw test              # 11 tests, each one proves an attack or a defence
./mvnw spring-boot:run   # then open http://localhost:8080 and log in as  user / password
```

| Attack | Vulnerable | Safe | What to watch |
|--------|-----------|------|---------------|
| CSRF | Open `attacker-site/csrf-get-attack.html`, click | Open `attacker-site/csrf-post-attack.html`, click → **403** | Console prints `[CSRF] ...`; then use `/transfer-form` (works, view source to see `_csrf`) |
| XSS | `/xss`, post `<script>alert('XSS')</script>` | `/xss-safe` shows it as text | Then post `<script>fetch('/steal?cookie='+document.cookie)</script>` on `/xss` and check the console: `ui_token` leaks, `JSESSIONID` doesn't |
| CORS | Serve `attacker-site` on **9091**, click → blocked | Serve on **9090**, click → JSON shown | Commands below |
| SQLi | `/find?name=' OR '1'='1` → 2 rows | `/find-safe?name=' OR '1'='1` → `[]` | Console shows both SQL statements |

Serve the attacker pages from another origin (for CORS):
```bash
cd attacker-site && python3 -m http.server 9090
```
```bash
cd attacker-site && python3 -m http.server 9091
```
Then open `http://localhost:9090/cors-test.html` (allowed) vs `http://localhost:9091/cors-test.html` (blocked).

### Break it on purpose (practice)
1. Change `th:action` to `action` in `transfer-form.html`. Predict the result, then run it.
2. Add `.csrf(c -> c.disable())`. Which test fails, and why?
3. Change the `GET /transfer` endpoint into a `@PostMapping` and retry `csrf-get-attack.html`.
4. Add the header `Content-Security-Policy: script-src 'self'` (hint: `http.headers(h -> h.contentSecurityPolicy(...))`) and retry the XSS on `/xss`.
