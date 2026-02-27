/*
 Noification System
*/

enum MessageType {
    SMS, EMAIL, WHATSAPP
}

abstract class Message {
    public abstract MessageType getType();
}

/* -------------------- Messages -------------------- */

final class SMS extends Message {
    private final String phoneNumber;
    private final String text;

    public SMS(String phoneNumber, String text) {
        this.phoneNumber = phoneNumber;
        this.text = text;
    }

    @Override
    public MessageType getType() { return MessageType.SMS; }

    public String getPhoneNumber() { return phoneNumber; }
    public String getText() { return text; }
}

final class Email extends Message {
    private final String emailAddress;
    private final String subject;
    private final String body;

    // removed stray semicolon; fixed
    public Email(String emailAddress, String subject, String body) {
        this.emailAddress = emailAddress;
        this.subject = subject;
        this.body = body;
    }

    @Override
    public MessageType getType() { return MessageType.EMAIL; }

    public String getEmailAddress() { return emailAddress; }
    public String getSubject() { return subject; }
    public String getBody() { return body; }
}

final class Whatsapp extends Message {
    private final String phoneNumber;
    private final String text;

    public Whatsapp(String phoneNumber, String text) {
        this.phoneNumber = phoneNumber;
        this.text = text;
    }

    @Override
    public MessageType getType() { return MessageType.WHATSAPP; }

    public String getPhoneNumber() { return phoneNumber; }
    public String getText() { return text; }
}

/* -------------------- Factory -------------------- */

class MessageFactory {
    public SMS createSMS(String phoneNumber, String text) {
        return new SMS(phoneNumber, text);
    }
    public Email createEmail(String emailAddress, String subject, String body) {
        return new Email(emailAddress, subject, body);
    }
    public Whatsapp createWhatsapp(String phoneNumber, String text) {
        return new Whatsapp(phoneNumber, text);
    }
}

/* -------------------- Handlers -------------------- */

abstract class Handler {
    abstract void send(Message msg);
}

class SMSHandler extends Handler {
    @Override
    public void send(Message msg) {
        if (msg.getType() != MessageType.SMS) {
            throw new IllegalArgumentException("SMSHandler can only send SMS messages");
        }
        SMS sms = (SMS) msg;
        System.out.println("SMS to: " + sms.getPhoneNumber() + " | " + sms.getText());
    }
}

class WhatsappHandler extends Handler {
    @Override
    public void send(Message msg) {
        if (msg.getType() != MessageType.WHATSAPP) {
            throw new IllegalArgumentException("WhatsappHandler can only send Whatsapp messages");
        }
        Whatsapp wa = (Whatsapp) msg;
        System.out.println("WhatsApp to: " + wa.getPhoneNumber() + " | " + wa.getText());
    }
}

class EmailHandler extends Handler {
    @Override
    public void send(Message msg) {
        if (msg.getType() != MessageType.EMAIL) {
            throw new IllegalArgumentException("EmailHandler can only send Email messages");
        }
        Email em = (Email) msg;
        System.out.println(
            "Email to: " + em.getEmailAddress() +
            " | Subject: " + em.getSubject() +
            " | Body: " + em.getBody()
        );
    }
}

class MessageService {
    private final Map<MessageType, Handler> handlers = new HashMap<>();

    public MessageService() {
        // default wiring
        handlers.put(MessageType.SMS,      new SMSHandler());
        handlers.put(MessageType.EMAIL,    new EmailHandler());
        handlers.put(MessageType.WHATSAPP, new WhatsappHandler());
    }

    // allow custom/override wiring if needed
    public void register(MessageType type, Handler handler) {
        handlers.put(Objects.requireNonNull(type), Objects.requireNonNull(handler));
    }

    public void send(Message msg) {
        Objects.requireNonNull(msg, "msg");
        Handler h = handlers.get(msg.getType());
        if (h == null) throw new IllegalStateException("No handler for: " + msg.getType());
        h.send(msg); // each handler validates & casts
    }
}
