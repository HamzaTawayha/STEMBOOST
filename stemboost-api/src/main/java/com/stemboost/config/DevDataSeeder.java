package com.stemboost.config;

import com.stemboost.model.LearningPath;
import com.stemboost.model.Module;
import com.stemboost.repository.LearningPathRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class DevDataSeeder implements CommandLineRunner {

    private final LearningPathRepository learningPathRepository;

    @Value("${app.seed-demo-data:true}")
    private boolean seedDemoData;

    @Override
    public void run(String... args) {
        if (!seedDemoData) {
            log.info("Demo data seeding disabled.");
            return;
        }

        if (learningPathRepository.count() > 0) {
            log.info("Learning paths already exist. Skipping demo data seeding.");
            return;
        }

        learningPathRepository.save(createLinearAlgebraPath());
        learningPathRepository.save(createAbstractAlgebraPath());
        log.info("Seeded demo learning paths for local development.");
    }

    private LearningPath createLinearAlgebraPath() {
        LearningPath path = new LearningPath(
                "Foundations of Linear Algebra",
                "An accessible introduction to vectors, spaces, transformations, and eigensystems.",
                "medium",
                40
        );
        path.setDurationWeeks(6);
        path.setCourseGoals("Build a conceptual understanding of linear algebra without relying on visual intuition.");
        path.addSkill("Linear Algebra");
        path.addSkill("Abstract Reasoning");
        path.addSkill("Matrix Theory");
        path.addPrerequisite("Basic algebra");
        path.addLearningOutcome("Explain vectors, bases, and dimension.");
        path.addLearningOutcome("Interpret linear maps and eigendata.");

        path.addModule(createModule(
                "lin-1",
                "Vectors and Linear Combinations",
                "Introduction to vectors as abstract mathematical objects.",
                1,
                "/assets/pdfs/linear-algebra.pdf",
                "1-25",
                "Vector definition",
                "Scalar multiplication",
                "Linear combinations"
        ));
        path.addModule(createModule(
                "lin-2",
                "Vector Spaces and Basis",
                "Explore spanning sets, linear independence, and basis vectors.",
                2,
                "/assets/pdfs/linear-algebra.pdf",
                "26-75",
                "Vector spaces",
                "Subspaces",
                "Basis and span"
        ));
        path.addModule(createModule(
                "lin-3",
                "Linear Transformations",
                "Connect transformations with matrices and kernels.",
                3,
                "/assets/pdfs/linear-algebra.pdf",
                "76-155",
                "Matrix representation",
                "Kernel and image",
                "Rank-nullity"
        ));
        path.addModule(createModule(
                "lin-4",
                "Eigenvalues and Orthogonality",
                "Study eigenvectors, projections, and orthogonal structure.",
                4,
                "/assets/pdfs/linear-algebra.pdf",
                "156-240",
                "Eigenvalues",
                "Inner products",
                "Orthogonal projection"
        ));

        return path;
    }

    private LearningPath createAbstractAlgebraPath() {
        LearningPath path = new LearningPath(
                "Foundations of Abstract Algebra",
                "A beginner-friendly path through groups, rings, and algebraic structure.",
                "medium",
                36
        );
        path.setDurationWeeks(6);
        path.setCourseGoals("Develop confidence with algebraic structures and formal reasoning.");
        path.addSkill("Abstract Algebra");
        path.addSkill("Proof Writing");
        path.addSkill("Symbolic Reasoning");
        path.addPrerequisite("Comfort with algebraic manipulation");
        path.addLearningOutcome("Recognize the core properties of groups and rings.");
        path.addLearningOutcome("Follow and write short algebraic proofs.");

        path.addModule(createModule(
                "alg-1",
                "What Is an Algebraic Structure?",
                "Meet the language and motivation of abstract algebra.",
                1,
                "/assets/pdfs/abstract-algebra.pdf",
                "1-20",
                "Sets and operations",
                "Closure",
                "Examples of structure"
        ));
        path.addModule(createModule(
                "alg-2",
                "Groups and Subgroups",
                "Learn the axioms of groups and how subgroups behave.",
                2,
                "/assets/pdfs/abstract-algebra.pdf",
                "21-55",
                "Group axioms",
                "Subgroups",
                "Cyclic groups"
        ));
        path.addModule(createModule(
                "alg-3",
                "Rings and Homomorphisms",
                "Extend the story from one operation to two and map structures together.",
                3,
                "/assets/pdfs/abstract-algebra.pdf",
                "56-95",
                "Rings",
                "Ideals",
                "Homomorphisms"
        ));
        path.addModule(createModule(
                "alg-4",
                "Proof Practice",
                "Apply definitions and theorems in short guided proofs.",
                4,
                "/assets/pdfs/abstract-algebra.pdf",
                "96-125",
                "Direct proof",
                "Counterexamples",
                "Structure-preserving arguments"
        ));

        return path;
    }

    private Module createModule(
            String id,
            String title,
            String description,
            int orderIndex,
            String contentUrl,
            String pageRange,
            String... topics
    ) {
        Module module = new Module(id, title, description, orderIndex);
        module.setContentType("PDF");
        module.setContentUrl(contentUrl);
        module.setPageRange(pageRange);

        for (String topic : topics) {
            module.addTopic(topic);
        }

        return module;
    }
}
