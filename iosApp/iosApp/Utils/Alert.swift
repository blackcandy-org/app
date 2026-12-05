import SwiftUI
import sharedKit

struct AlertMessageCover {
    static func toString(_ message: AlertMessage?) -> String {
        guard let message = message else {
            return ""
        }

        switch message {
        case let message as AlertMessage.String:
            return message.value ?? ""
        case let message as AlertMessage.LocalizedString:
            return getLocalizedString(definedMessage: message.value)
        default:
            return ""
        }
    }

    private static func getLocalizedString(definedMessage: AlertMessage.DefinedMessages) -> String {
        switch definedMessage {
        case .unsupportedServer:
            return String(localized: "text.unsupported_server")
        case .invalidServerAddress:
            return String(localized: "text.invalid_server_address")
        case .unsupportedApp:
            return String(localized: "text.unsupported_app")
        case .addedToPlaylist:
            return String(localized: "text.added_to_playlist")
        default:
            return ""
        }
    }

    static func getActionText(action: AlertMessage.Action) -> String {
        switch action {
        case .retry:
            return String(localized: "label.retry")
        default:
            return ""
        }
    }
}

extension View {
    @ViewBuilder func alertMessage(
        _ message: AlertMessage?,
        onShown: @escaping () -> Void,
        onAction: ((AlertMessage.Action) -> Void)? = nil
    ) -> some View {
        let alertMessage = AlertMessageCover.toString(message)

        alert(
            alertMessage,
            isPresented: Binding(
                get: { !alertMessage.isEmpty },
                set: { presented in
                    print(presented)
                    if !presented { onShown() }
                }
            )
        ) {
            if let onAction, let action = message?.action {
                Button(AlertMessageCover.getActionText(action: action)) { onAction(action) }
                Button("label.ok", role: .cancel) {}
            }
        }
    }

}
