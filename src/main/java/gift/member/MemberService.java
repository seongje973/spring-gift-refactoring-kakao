package gift.member;

import gift.auth.JwtProvider;
import gift.auth.TokenResponse;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class MemberService {
    private final MemberRepository memberRepository;
    private final JwtProvider jwtProvider;

    public MemberService(MemberRepository memberRepository, JwtProvider jwtProvider) {
        this.memberRepository = memberRepository;
        this.jwtProvider = jwtProvider;
    }

    public TokenResponse register(MemberRequest request) {
        if (memberRepository.existsByEmail(request.email())) {
            throw new IllegalArgumentException("Email is already registered.");
        }

        final Member member = memberRepository.save(new Member(request.email(), request.password()));
        final String token = jwtProvider.createToken(member.getEmail());
        return new TokenResponse(token);
    }

    /**
     * Entities for the admin member screen, which reads member.email and member.point.
     */
    public List<Member> getAllMembers() {
        return memberRepository.findAll();
    }

    public void createMemberForAdmin(String email, String password) {
        if (memberRepository.existsByEmail(email)) {
            throw new IllegalArgumentException("Email is already registered.");
        }

        memberRepository.save(new Member(email, password));
    }

    public Member getMemberForAdmin(Long id) {
        return memberRepository
                .findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Member not found. id=" + id));
    }

    public void updateMemberForAdmin(Long id, String email, String password) {
        final Member member = getMemberForAdmin(id);
        member.update(email, password);
        memberRepository.save(member);
    }

    public void chargePointForAdmin(Long id, int amount) {
        final Member member = getMemberForAdmin(id);
        member.chargePoint(amount);
        memberRepository.save(member);
    }

    public void deleteMemberForAdmin(Long id) {
        memberRepository.deleteById(id);
    }

    public TokenResponse login(MemberRequest request) {
        final Member member = memberRepository
                .findByEmail(request.email())
                .orElseThrow(() -> new IllegalArgumentException("Invalid email or password."));

        if (member.getPassword() == null || !member.getPassword().equals(request.password())) {
            throw new IllegalArgumentException("Invalid email or password.");
        }

        final String token = jwtProvider.createToken(member.getEmail());
        return new TokenResponse(token);
    }
}
