import UIKit
import Shared
import FirebaseCore
import FirebaseAuth
import GoogleSignIn
import AuthenticationServices
import CryptoKit

/// The native Google and Apple sign-in sheets for pilgrimage groups (Kotlin: IosSignIn, SocialSignIn.ios.kt).
/// Each callback gets one shape: a token on success, nothing when cancelled, only a reason when it failed.
enum SignInSheets {
    static func install() {
        if let clientID = FirebaseApp.app()?.options.clientID {
            GIDSignIn.sharedInstance.configuration = GIDConfiguration(clientID: clientID)
        }

        IosSignIn.shared.google = { onResult in
            guard let root = topViewController() else {
                _ = onResult(nil, nil, nil, "Nothing to show the Google sign-in from")
                return
            }
            GIDSignIn.sharedInstance.signIn(withPresenting: root) { result, error in
                if let error = error {
                    if let e = error as? GIDSignInError, e.code == .canceled {
                        _ = onResult(nil, nil, nil, nil)
                    } else {
                        _ = onResult(nil, nil, nil, error.localizedDescription)
                    }
                    return
                }
                guard let user = result?.user, let idToken = user.idToken?.tokenString else {
                    _ = onResult(nil, nil, nil, "Google returned no identity token")
                    return
                }
                _ = onResult(idToken, user.accessToken.tokenString, user.profile?.name, nil)
            }
        }

        IosSignIn.shared.apple = { onResult in
            let flow = AppleSignInFlow { token, nonce, name, failure in
                _ = onResult(token, nonce, name, failure)
            }
            AppleSignInFlow.current = flow   // kept alive until Apple answers
            flow.start()
        }

        IosSignIn.shared.revokeApple = { onResult in
            guard let code = AppleSignInFlow.authorizationCode else {
                _ = onResult(KotlinBoolean(bool: false))
                return
            }
            AppleSignInFlow.authorizationCode = nil   // single use
            Auth.auth().revokeToken(withAuthorizationCode: code) { error in
                _ = onResult(KotlinBoolean(bool: error == nil))
            }
        }
    }

    static func topViewController() -> UIViewController? {
        var top = UIApplication.shared.connectedScenes
            .compactMap { ($0 as? UIWindowScene)?.keyWindow }
            .first?.rootViewController
        while let presented = top?.presentedViewController { top = presented }
        return top
    }
}

/// Sign in with Apple, with the nonce Firebase needs (it checks the SHA-256 Apple signed against the raw one).
final class AppleSignInFlow: NSObject, ASAuthorizationControllerDelegate, ASAuthorizationControllerPresentationContextProviding {
    static var current: AppleSignInFlow?
    /** From the latest Apple sign-in; account deletion uses it to revoke the token. */
    static var authorizationCode: String?

    private let onResult: (String?, String?, String?, String?) -> Void
    private let rawNonce = AppleSignInFlow.randomNonce()

    init(onResult: @escaping (String?, String?, String?, String?) -> Void) {
        self.onResult = onResult
    }

    func start() {
        let request = ASAuthorizationAppleIDProvider().createRequest()
        request.requestedScopes = [.fullName]
        request.nonce = SHA256.hash(data: Data(rawNonce.utf8)).map { String(format: "%02x", $0) }.joined()
        let controller = ASAuthorizationController(authorizationRequests: [request])
        controller.delegate = self
        controller.presentationContextProvider = self
        controller.performRequests()
    }

    func presentationAnchor(for controller: ASAuthorizationController) -> ASPresentationAnchor {
        UIApplication.shared.connectedScenes.compactMap { ($0 as? UIWindowScene)?.keyWindow }.first ?? ASPresentationAnchor()
    }

    func authorizationController(controller: ASAuthorizationController, didCompleteWithAuthorization authorization: ASAuthorization) {
        defer { AppleSignInFlow.current = nil }
        guard let credential = authorization.credential as? ASAuthorizationAppleIDCredential,
              let data = credential.identityToken, let token = String(data: data, encoding: .utf8) else {
            onResult(nil, nil, nil, "Apple returned no identity token")
            return
        }
        AppleSignInFlow.authorizationCode = credential.authorizationCode.flatMap { String(data: $0, encoding: .utf8) }
        // Apple gives the name only the first time someone signs in to this app.
        let name = PersonNameComponentsFormatter().string(from: credential.fullName ?? PersonNameComponents())
            .trimmingCharacters(in: .whitespacesAndNewlines)
        onResult(token, rawNonce, name.isEmpty ? nil : name, nil)
    }

    func authorizationController(controller: ASAuthorizationController, didCompleteWithError error: Error) {
        defer { AppleSignInFlow.current = nil }
        if let e = error as? ASAuthorizationError, e.code == .canceled {
            onResult(nil, nil, nil, nil)
        } else {
            onResult(nil, nil, nil, error.localizedDescription)
        }
    }

    private static func randomNonce(length: Int = 32) -> String {
        let charset = Array("0123456789ABCDEFGHIJKLMNOPQRSTUVXYZabcdefghijklmnopqrstuvwxyz-._")
        var bytes = [UInt8](repeating: 0, count: length)
        _ = SecRandomCopyBytes(kSecRandomDefault, length, &bytes)
        return String(bytes.map { charset[Int($0) % charset.count] })
    }
}
