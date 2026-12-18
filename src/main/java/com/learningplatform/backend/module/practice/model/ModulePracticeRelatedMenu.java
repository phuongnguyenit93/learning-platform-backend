package com.learningplatform.backend.module.practice.model;

import com.learningplatform.backend.module.menu.model.MenuNodeType;
import com.learningplatform.backend.module.menu.model.ModuleMenu;
import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinColumns;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.MapsId;
import jakarta.persistence.Table;
import org.hibernate.annotations.Check;
import org.hibernate.annotations.Immutable;

/** Links one practice brief to one or more CHAPTER or SECTION menu nodes. */
@Entity
@Immutable
@Check(constraints = "MENU_NODE_TYPE IN ('CHAPTER', 'SECTION')")
@Table(name = "MODULE_PRACTICE_RELATED_MENU",
        indexes = {
                @Index(name = "IX_MPRM_PRACTICE_SORT", columnList = "PRACTICE_ID, SORT_ORDER, MENU_ID"),
                @Index(name = "IX_MPRM_MENU", columnList = "MENU_ID")
        })
public class ModulePracticeRelatedMenu {

    @EmbeddedId
    private ModulePracticeRelatedMenuId id;

    @MapsId("practiceId")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "PRACTICE_ID", nullable = false,
            foreignKey = @ForeignKey(name = "FK_MPRM_PRACTICE"))
    private ModulePractice practice;

    @Enumerated(EnumType.STRING)
    @Column(name = "MENU_NODE_TYPE", nullable = false, length = 20)
    private MenuNodeType menuNodeType;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumns({
            @JoinColumn(name = "MENU_ID", referencedColumnName = "ID", insertable = false, updatable = false),
            @JoinColumn(name = "MENU_NODE_TYPE", referencedColumnName = "NODE_TYPE", insertable = false, updatable = false)
    })
    private ModuleMenu menu;

    @Column(name = "SORT_ORDER", nullable = false)
    private Integer sortOrder;

    protected ModulePracticeRelatedMenu() {
    }

    public ModulePracticeRelatedMenuId getId() { return id; }
    public ModulePractice getPractice() { return practice; }
    public MenuNodeType getMenuNodeType() { return menuNodeType; }
    public ModuleMenu getMenu() { return menu; }
    public Integer getSortOrder() { return sortOrder; }
}
