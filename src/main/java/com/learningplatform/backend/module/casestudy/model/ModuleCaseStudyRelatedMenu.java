package com.learningplatform.backend.module.casestudy.model;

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

@Entity
@Immutable
@Check(constraints = "MENU_NODE_TYPE = 'SECTION'")
@Table(name = "MODULE_CASESTUDY_RELATED_MENU",
        indexes = {
                @Index(name = "IX_MCRM_CS_SORT", columnList = "CASESTUDY_ID, SORT_ORDER, MENU_ID"),
                @Index(name = "IX_MCRM_MENU", columnList = "MENU_ID")
        })
public class ModuleCaseStudyRelatedMenu {

    @EmbeddedId
    private ModuleCaseStudyRelatedMenuId id;

    @MapsId("caseStudyId")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "CASESTUDY_ID", nullable = false, foreignKey = @ForeignKey(name = "FK_MCRM_CASESTUDY"))
    private ModuleCaseStudy caseStudy;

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

    protected ModuleCaseStudyRelatedMenu() {
    }

    public ModuleCaseStudyRelatedMenuId getId() { return id; }
    public ModuleCaseStudy getCaseStudy() { return caseStudy; }
    public MenuNodeType getMenuNodeType() { return menuNodeType; }
    public ModuleMenu getMenu() { return menu; }
    public Integer getSortOrder() { return sortOrder; }
}
