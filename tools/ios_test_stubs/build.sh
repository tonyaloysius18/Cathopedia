#!/bin/sh
# Empty stand-ins for the Firebase frameworks, so the iOS simulator test program can link.
# The app gets the real ones from Xcode (Swift Package Manager), which a Gradle-only test
# build never sees. No test may call Firebase: these do nothing.
# If a Firebase update brings "Undefined symbols ... _OBJC_CLASS_$_FIRxyz", add the class below.
set -e
out="$1"
mkdir -p "$out"
cat > "$out/stubs.m" <<'M'
#import <Foundation/Foundation.h>
@interface FIRDocumentReference : NSObject
@end
@implementation FIRDocumentReference
@end
M
xcrun --sdk iphonesimulator clang -target arm64-apple-ios15.0-simulator -fobjc-arc \
    -c "$out/stubs.m" -o "$out/stubs.o"
for name in FirebaseCore FirebaseAuth FirebaseFirestore FirebaseFirestoreInternal; do
    mkdir -p "$out/$name.framework"
    xcrun libtool -static -o "$out/$name.framework/$name" "$out/stubs.o"
done
