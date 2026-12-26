/*
 

import com.phms.pojo.Review;
import com.phms.service.ReviewService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/reviews")
public class ReviewController {

    @Autowired
    private ReviewService reviewService;

    // 获取当前用户的所有评价
    @GetMapping("/my")
    public List<Review> getMyReviews(Principal principal) {
        Long userId = getUserId(principal);
        return reviewService.findByUserId(userId);
    }

    // 获取所有评价（用于测试或管理查看）
    @GetMapping("/all")
    public List<Review> getAllReviews() {
        return reviewService.findAll();
    }

    // 新增评价
    @PostMapping("/add")
    public Review addReview(@RequestBody Review review, Principal principal) {
        Long userId = getUserId(principal);
        review.setUserId(userId);
        return reviewService.save(review);
    }

    // 修改评价
    @PutMapping("/update/{id}")
    public Object updateReview(@PathVariable String id, @RequestBody Review updated, Principal principal) {
        Long userId = getUserId(principal);

        Optional<Review> optional = reviewService.findById(id);
        if (!optional.isPresent()) return "评价不存在";

        Review old = optional.get();
        if (!userId.equals(old.getUserId())) return "权限不足";

        old.setContent(updated.getContent());
        old.setRating(updated.getRating());
        return reviewService.save(old);
    }

    // 删除评价
    @DeleteMapping("/delete/{id}")
    public Object deleteReview(@PathVariable String id, Principal principal) {
        Long userId = getUserId(principal);

        Optional<Review> optional = reviewService.findById(id);
        if (!optional.isPresent()) return "评价不存在";

        Review review = optional.get();
        if (!userId.equals(review.getUserId())) return "权限不足";

        reviewService.deleteById(id);
        return "删除成功";
    }

    // 工具方法：从 Principal 获取 userId，如果未登录默认用测试用户 ID
    private Long getUserId(Principal principal) {
        if (principal == null) {
            return 999L; // 测试阶段统一使用的用户 ID
        }
        try {
            return Long.valueOf(principal.getName());
        } catch (NumberFormatException e) {
            return 999L; // 防止解析异常，回退测试用户
        }
    }
}
*/